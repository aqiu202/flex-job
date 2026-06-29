package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.clock.ClockProvider;
import com.github.aqiu202.sched.core.clock.SystemClockProvider;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;

/**
 * 基于时间轮（HashedWheelTimer）算法实现的 {@link OnceScheduler}。
 * <p>
 * 设计参考自 Netty 的 HashedWheelTimer：
 * <ul>
 *     <li>底层使用一个固定大小的环形数组（wheel），每个槽位（bucket）维护一个双向链表保存待执行任务；</li>
 *     <li>由一个 worker 线程按照固定 tick 周期推进指针；当 tick 落在某个槽位上时，遍历该槽位中的任务，
 *     对剩余轮数（remainingRounds）为 0 的任务进行触发，其余则将剩余轮数减 1；</li>
 *     <li>新提交的任务先进入一个无锁队列，由 worker 在每个 tick 推进前批量转移到对应的槽位中，
 *     以避免提交端与执行端的锁竞争；</li>
 *     <li>任务的执行默认在 worker 线程上同步进行（与 Netty 行为一致）。如果任务存在阻塞或较重的计算，
 *     建议传入额外的 {@link Executor} 将真实业务派发出去，避免阻塞 tick 推进。</li>
 * </ul>
 * 时间轮在处理大量短延时任务时性能优势明显（O(1) 的提交与触发开销），适用于调度密集型的任务触发场景。
 */
public class HashedWheelOnceScheduler extends AbstractOnceScheduler {

    /**
     * 默认 tick 间隔：100ms
     */
    public static final long DEFAULT_TICK_DURATION_MS = 100L;
    /**
     * 默认时间轮槽位数：512
     */
    public static final int DEFAULT_WHEEL_SIZE = 512;

    private static final int WORKER_STATE_INIT = 0;
    private static final int WORKER_STATE_STARTED = 1;
    private static final int WORKER_STATE_SHUTDOWN = 2;

    private final long tickDurationMs;
    private final HashedWheelBucket[] wheel;
    private final int mask;
    private final ThreadFactory threadFactory;
    private final Executor taskExecutor;

    private final Queue<HashedWheelTimeout> pendingTimeouts = new ConcurrentLinkedQueue<>();
    private final AtomicLong pendingCount = new AtomicLong();

    private final AtomicInteger workerState = new AtomicInteger(WORKER_STATE_INIT);
    private volatile CountDownLatch startTimeInitialized = new CountDownLatch(1);
    private volatile long startTime;
    private volatile Thread workerThread;

    public HashedWheelOnceScheduler() {
        this(DEFAULT_TICK_DURATION_MS, TimeUnit.MILLISECONDS, DEFAULT_WHEEL_SIZE);
    }

    public HashedWheelOnceScheduler(long tickDuration, TimeUnit unit, int ticksPerWheel) {
        this(tickDuration, unit, ticksPerWheel, defaultThreadFactory(), null);
    }

    /**
     * @param tickDuration  每个 tick 的持续时间
     * @param unit          tick 时间单位
     * @param ticksPerWheel 时间轮槽位数（实际会向上规整到 2 的幂）
     * @param threadFactory 用于创建 worker 线程的工厂
     * @param taskExecutor  可选的任务执行器；为 {@code null} 时任务在 worker 线程上直接执行
     */
    public HashedWheelOnceScheduler(long tickDuration, TimeUnit unit, int ticksPerWheel,
                                    ThreadFactory threadFactory, Executor taskExecutor) {
        Objects.requireNonNull(unit, "unit");
        if (tickDuration <= 0) {
            throw new IllegalArgumentException("tickDuration must be greater than 0");
        }
        if (ticksPerWheel <= 0) {
            throw new IllegalArgumentException("ticksPerWheel must be greater than 0");
        }
        this.tickDurationMs = Math.max(1L, unit.toMillis(tickDuration));
        this.wheel = this.createWheel(ticksPerWheel);
        this.mask = wheel.length - 1;
        this.threadFactory = Objects.requireNonNull(threadFactory, "threadFactory");
        this.taskExecutor = taskExecutor;
    }

    private static ThreadFactory defaultThreadFactory() {
        return runnable -> {
            Thread thread = new Thread(runnable, "hashed-wheel-once-scheduler");
            thread.setDaemon(true);
            return thread;
        };
    }

    private HashedWheelBucket[] createWheel(int ticksPerWheel) {
        int normalized = 1;
        while (normalized < ticksPerWheel) {
            normalized <<= 1;
        }
        HashedWheelBucket[] buckets = new HashedWheelBucket[normalized];
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = new HashedWheelBucket();
        }
        return buckets;
    }

    @Override
    public void schedule(Runnable runnable, long delay, TimeUnit timeUnit) {
        // 未暂停但是已经取消的状态不执行任务
        if (!this.isPaused() && this.isCanceled()) {
            return;
        }
        Objects.requireNonNull(runnable, "runnable");
        Objects.requireNonNull(timeUnit, "timeUnit");

        start();

        long delayMs = timeUnit.toMillis(delay);
        long deadline = currentTimeMillis() + delayMs - startTime;
        // 防止溢出
        if (delayMs > 0 && deadline < 0) {
            deadline = Long.MAX_VALUE;
        }
        HashedWheelTimeout timeout = new HashedWheelTimeout(runnable, deadline);
        pendingCount.incrementAndGet();
        pendingTimeouts.add(timeout);
    }

    private long currentTimeMillis() {
        ClockProvider clockProvider = this.getClockProvider();
        if (clockProvider == null) {
            clockProvider = SystemClockProvider.INSTANCE;
        }
        return clockProvider.get().millis();
    }

    private void start() {
        switch (workerState.get()) {
            case WORKER_STATE_INIT:
                if (workerState.compareAndSet(WORKER_STATE_INIT, WORKER_STATE_STARTED)) {
                    Thread thread = threadFactory.newThread(new Worker());
                    this.workerThread = thread;
                    thread.start();
                }
                break;
            case WORKER_STATE_STARTED:
                break;
            case WORKER_STATE_SHUTDOWN:
                throw new IllegalStateException("scheduler has been shut down");
            default:
                throw new IllegalStateException("invalid worker state");
        }
        // 等待 worker 完成 startTime 初始化，确保后续相对时间计算正确
        while (startTime == 0) {
            try {
                startTimeInitialized.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    @Override
    public void pause() {
        this.paused = true;
        this.cancel(true);
    }

    @Override
    public void resume() {
        this.paused = false;
        // 清理上一次运行残留的状态
        pendingTimeouts.clear();
        pendingCount.set(0);
        for (HashedWheelBucket bucket : wheel) {
            bucket.clear();
        }
        this.startTime = 0;
        this.startTimeInitialized = new CountDownLatch(1);
        this.workerThread = null;
        // 允许重新启动 worker
        this.workerState.set(WORKER_STATE_INIT);
        this.canceled = false;
    }

    @Override
    public void cancel(boolean forceCancel) {
        if (this.isCanceled()) {
            return;
        }
        this.canceled = true;

        int previous = workerState.getAndSet(WORKER_STATE_SHUTDOWN);
        if (previous == WORKER_STATE_SHUTDOWN) {
            return;
        }
        Thread thread = this.workerThread;
        if (thread == null) {
            return;
        }
        if (forceCancel) {
            thread.interrupt();
        }
        // 不要 join 自身线程，避免在 worker 内部调用 cancel 时死等
        if (Thread.currentThread() != thread) {
            try {
                thread.join(Math.max(tickDurationMs * 2, 100L));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    long pendingTimeouts() {
        return pendingCount.get();
    }

    /**
     * 时间轮 worker 线程，负责按照 tick 周期推进时间轮指针。
     */
    private final class Worker implements Runnable {

        private long tick;

        @Override
        public void run() {
            startTime = currentTimeMillis();
            if (startTime == 0) {
                // 0 被用作未初始化的哨兵值
                startTime = 1;
            }
            startTimeInitialized.countDown();

            do {
                long deadline = waitForNextTick();
                if (deadline > 0) {
                    int idx = (int) (tick & mask);
                    transferTimeoutsToBuckets();
                    HashedWheelBucket bucket = wheel[idx];
                    bucket.expireTimeouts(deadline);
                    tick++;
                }
            } while (workerState.get() == WORKER_STATE_STARTED);

            // 关闭过程中清理资源
            for (HashedWheelBucket bucket : wheel) {
                bucket.clear();
            }
            while (pendingTimeouts.poll() != null) {
                pendingCount.decrementAndGet();
            }
        }

        /**
         * 将 pending 队列中的任务转移到对应的槽位，每次最多转移 100000 个以避免饥饿。
         */
        private void transferTimeoutsToBuckets() {
            for (int i = 0; i < 100000; i++) {
                HashedWheelTimeout timeout = pendingTimeouts.poll();
                if (timeout == null) {
                    break;
                }
                long calculated = timeout.deadline / tickDurationMs;
                timeout.remainingRounds = (calculated - tick) / wheel.length;
                final long ticks = Math.max(calculated, tick);
                int stopIndex = (int) (ticks & mask);
                wheel[stopIndex].addTimeout(timeout);
            }
        }

        /**
         * 自旋/休眠等待到下一个 tick 触发时间。
         *
         * @return 经过 worker 起点的偏移时间，若需要立即退出则返回 -1
         */
        private long waitForNextTick() {
            long deadline = tickDurationMs * (tick + 1);
            for (; ; ) {
                final long currentTime = currentTimeMillis() - startTime;
                long sleepTimeMs = deadline - currentTime;
                if (sleepTimeMs <= 0) {
                    if (currentTime == Long.MIN_VALUE) {
                        return -Long.MAX_VALUE;
                    }
                    return currentTime;
                }
                try {
                    // 小延时使用 parkNanos，避免 sleep 在某些平台上不精确
                    if (sleepTimeMs <= 10L) {
                        LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(sleepTimeMs));
                    } else {
                        Thread.sleep(sleepTimeMs);
                    }
                } catch (InterruptedException e) {
                    if (workerState.get() == WORKER_STATE_SHUTDOWN) {
                        return -1L;
                    }
                }
            }
        }
    }

    /**
     * 时间轮中的任务节点。使用双向链表，便于 O(1) 摘除。
     */
    private final class HashedWheelTimeout {

        private final Runnable runnable;
        /** 任务被触发的相对时间（相对于 worker 启动时刻），单位毫秒 */
        private final long deadline;
        /** 剩余圈数，每经过 wheel.length 个 tick 减 1，归 0 后触发 */
        private long remainingRounds;

        private HashedWheelTimeout next;
        private HashedWheelTimeout prev;

        private volatile boolean expired;

        HashedWheelTimeout(Runnable runnable, long deadline) {
            this.runnable = runnable;
            this.deadline = deadline;
        }

        void expire() {
            if (expired) {
                return;
            }
            expired = true;
            try {
                if (taskExecutor != null) {
                    taskExecutor.execute(runnable);
                } else {
                    runnable.run();
                }
            } catch (Throwable t) {
                Thread thread = workerThread;
                if (thread != null) {
                    Thread.UncaughtExceptionHandler handler = thread.getUncaughtExceptionHandler();
                    if (handler != null) {
                        handler.uncaughtException(thread, t);
                    }
                }
            }
        }
    }

    /**
     * 时间轮的一个槽位，维护一个双向链表用于存放该槽位上的任务。
     * 仅由 worker 线程访问，无需额外同步。
     */
    private final class HashedWheelBucket {

        private HashedWheelTimeout head;
        private HashedWheelTimeout tail;

        void addTimeout(HashedWheelTimeout timeout) {
            if (head == null) {
                head = tail = timeout;
            } else {
                tail.next = timeout;
                timeout.prev = tail;
                tail = timeout;
            }
        }

        void expireTimeouts(long deadline) {
            HashedWheelTimeout timeout = head;
            while (timeout != null) {
                HashedWheelTimeout next = timeout.next;
                if (timeout.remainingRounds <= 0) {
                    next = remove(timeout);
                    if (timeout.deadline <= deadline) {
                        timeout.expire();
                    } else {
                        // 理论上不会进入此分支，仅作为安全保护
                        throw new IllegalStateException(
                                String.format("timeout.deadline (%d) > deadline (%d)",
                                        timeout.deadline, deadline));
                    }
                } else {
                    timeout.remainingRounds--;
                }
                timeout = next;
            }
        }

        HashedWheelTimeout remove(HashedWheelTimeout timeout) {
            HashedWheelTimeout next = timeout.next;
            if (timeout.prev != null) {
                timeout.prev.next = next;
            }
            if (timeout.next != null) {
                timeout.next.prev = timeout.prev;
            }
            if (timeout == head) {
                if (timeout == tail) {
                    head = null;
                    tail = null;
                } else {
                    head = next;
                }
            } else if (timeout == tail) {
                tail = timeout.prev;
            }
            timeout.prev = null;
            timeout.next = null;
            pendingCount.decrementAndGet();
            return next;
        }

        void clear() {
            for (; ; ) {
                if (pollTimeout() == null) {
                    return;
                }
            }
        }

        private HashedWheelTimeout pollTimeout() {
            HashedWheelTimeout h = this.head;
            if (h == null) {
                return null;
            }
            HashedWheelTimeout next = h.next;
            if (next == null) {
                tail = head = null;
            } else {
                head = next;
                next.prev = null;
            }
            h.next = null;
            h.prev = null;
            pendingCount.decrementAndGet();
            return h;
        }
    }
}
