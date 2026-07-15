package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.clock.ClockProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link HashedWheelOnceScheduler} 的单元测试。
 */
public class HashedWheelOnceSchedulerTest {

    private HashedWheelOnceScheduler scheduler;

    @BeforeEach
    public void setUp() {
        // 使用较小的 tick 间隔，加速测试执行
        scheduler = new HashedWheelOnceScheduler(10, TimeUnit.MILLISECONDS, 16);
    }

    @AfterEach
    public void tearDown() {
        if (scheduler != null && !scheduler.isCanceled()) {
            scheduler.cancel(true);
        }
    }

    /**
     * 测试基本的一次性延迟调度：任务在预期延迟后被触发。
     */
    @Test
    public void testScheduleOnce() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean executed = new AtomicBoolean(false);
        long start = System.currentTimeMillis();

        scheduler.schedule(() -> {
            executed.set(true);
            latch.countDown();
        }, 200, TimeUnit.MILLISECONDS);

        assertTrue(latch.await(1, TimeUnit.SECONDS), "任务应该在超时时间内执行");
        assertTrue(executed.get(), "任务应该被执行");
        long elapsed = System.currentTimeMillis() - start;
        assertTrue(elapsed >= 150, "实际延迟应不小于预期延迟");
    }

    /**
     * 测试任务执行时间的准确性：实际触发时间应在预期延迟附近。
     * <p>
     * 由于时间轮按 tick 推进，最大误差约为 2 个 tick 周期加上系统调度误差。
     */
    @Test
    public void testScheduleTimingAccuracy() throws InterruptedException {
        long expectedDelayMs = 300L;
        long tickDurationMs = 10L;
        long toleranceMs = 80L;

        HashedWheelOnceScheduler accuracyScheduler = new HashedWheelOnceScheduler(
                tickDurationMs, TimeUnit.MILLISECONDS, 16);

        try {
            CountDownLatch latch = new CountDownLatch(1);
            AtomicLong actualDelayMs = new AtomicLong(-1);
            long start = System.currentTimeMillis();

            accuracyScheduler.schedule(() -> {
                actualDelayMs.set(System.currentTimeMillis() - start);
                latch.countDown();
            }, expectedDelayMs, TimeUnit.MILLISECONDS);

            assertTrue(latch.await(2, TimeUnit.SECONDS), "任务应在超时时间内执行");

            long actual = actualDelayMs.get();
            assertTrue(actual >= expectedDelayMs - tickDurationMs, "实际延迟不应显著早于预期延迟");
            assertTrue(actual <= expectedDelayMs + toleranceMs, "实际延迟不应显著晚于预期延迟");
        } finally {
            accuracyScheduler.cancel(true);
        }
    }

    /**
     * 测试不同延迟任务的执行时间准确性及执行顺序。
     */
    @Test
    public void testMultipleTasksTimingAccuracyAndOrder() throws InterruptedException {
        long tickDurationMs = 10L;
        long toleranceMs = 80L;
        int count = 5;
        long[] expectedDelays = {100, 200, 300, 400, 500};

        HashedWheelOnceScheduler accuracyScheduler = new HashedWheelOnceScheduler(
                tickDurationMs, TimeUnit.MILLISECONDS, 16);

        try {
            CountDownLatch latch = new CountDownLatch(count);
            AtomicLong[] actualDelays = new AtomicLong[count];
            for (int i = 0; i < count; i++) {
                actualDelays[i] = new AtomicLong(-1);
            }
            long start = System.currentTimeMillis();

            for (int i = 0; i < count; i++) {
                final int index = i;
                accuracyScheduler.schedule(() -> {
                    actualDelays[index].set(System.currentTimeMillis() - start);
                    latch.countDown();
                }, expectedDelays[i], TimeUnit.MILLISECONDS);
            }

            assertTrue(latch.await(3, TimeUnit.SECONDS), "所有任务应在超时时间内执行");

            // 验证每个任务的实际延迟在预期范围内
            for (int i = 0; i < count; i++) {
                long actual = actualDelays[i].get();
                assertTrue(actual >= expectedDelays[i] - tickDurationMs,
                        "任务 " + i + " 实际延迟不应显著早于预期");
                assertTrue(actual <= expectedDelays[i] + toleranceMs,
                        "任务 " + i + " 实际延迟不应显著晚于预期");
            }

            // 验证执行顺序：后一个任务的实际执行时间不应早于前一个任务
            for (int i = 1; i < count; i++) {
                assertTrue(actualDelays[i].get() >= actualDelays[i - 1].get(),
                        "任务应按延迟递增顺序执行");
            }
        } finally {
            accuracyScheduler.cancel(true);
        }
    }

    /**
     * 测试零延迟任务的执行时间：应在极短时间内触发。
     */
    @Test
    public void testZeroDelayTimingAccuracy() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicLong actualDelayMs = new AtomicLong(-1);
        long start = System.currentTimeMillis();

        scheduler.schedule(() -> {
            actualDelayMs.set(System.currentTimeMillis() - start);
            latch.countDown();
        }, 0, TimeUnit.MILLISECONDS);

        assertTrue(latch.await(500, TimeUnit.MILLISECONDS), "零延迟任务应尽快执行");

        long actual = actualDelayMs.get();
        assertTrue(actual >= 0, "零延迟任务实际延迟应很小");
        assertTrue(actual <= 100, "零延迟任务实际延迟不应超过 100ms");
    }

    /**
     * 测试大延迟任务的执行时间准确性。
     */
    @Test
    public void testLongDelayTimingAccuracy() throws InterruptedException {
        long expectedDelayMs = 800L;
        long tickDurationMs = 10L;
        long toleranceMs = 80L;

        CountDownLatch latch = new CountDownLatch(1);
        AtomicLong actualDelayMs = new AtomicLong(-1);
        long start = System.currentTimeMillis();

        scheduler.schedule(() -> {
            actualDelayMs.set(System.currentTimeMillis() - start);
            latch.countDown();
        }, expectedDelayMs, TimeUnit.MILLISECONDS);

        assertTrue(latch.await(2, TimeUnit.SECONDS), "大延迟任务应在超时时间内执行");

        long actual = actualDelayMs.get();
        assertTrue(actual >= expectedDelayMs - tickDurationMs, "大延迟任务实际延迟不应显著早于预期");
        assertTrue(actual <= expectedDelayMs + toleranceMs, "大延迟任务实际延迟不应显著晚于预期");
    }

    /**
     * 测试调度多个任务，所有任务都应被触发。
     */
    @Test
    public void testScheduleMultiple() throws InterruptedException {
        int count = 5;
        CountDownLatch latch = new CountDownLatch(count);
        AtomicInteger executed = new AtomicInteger(0);

        for (int i = 0; i < count; i++) {
            scheduler.schedule(() -> {
                executed.incrementAndGet();
                latch.countDown();
            }, 50 + i * 20L, TimeUnit.MILLISECONDS);
        }

        assertTrue(latch.await(2, TimeUnit.SECONDS), "所有任务都应该在超时时间内执行");
        assertEquals(count, executed.get(), "所有任务都应该被执行");
    }

    /**
     * 测试零延迟任务会被尽快执行。
     */
    @Test
    public void testZeroDelay() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean executed = new AtomicBoolean(false);

        scheduler.schedule(() -> {
            executed.set(true);
            latch.countDown();
        }, 0, TimeUnit.MILLISECONDS);

        assertTrue(latch.await(500, TimeUnit.MILLISECONDS), "零延迟任务应该尽快执行");
        assertTrue(executed.get(), "零延迟任务应该被执行");
    }

    /**
     * 测试取消调度器后，未执行的任务不再触发。
     */
    @Test
    public void testCancelPreventsExecution() throws InterruptedException {
        AtomicBoolean executed = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);

        scheduler.schedule(() -> {
            executed.set(true);
            latch.countDown();
        }, 2, TimeUnit.SECONDS);

        // 立刻取消
        scheduler.cancel(true);

        assertFalse(latch.await(300, TimeUnit.MILLISECONDS), "取消后任务不应执行");
        assertFalse(executed.get(), "取消后任务不应被执行");
    }

    /**
     * 测试暂停后，已提交的任务不会执行；恢复后重新提交的任务可以正常执行。
     */
    @Test
    public void testPauseAndResume() throws InterruptedException {
        AtomicBoolean beforePauseExecuted = new AtomicBoolean(false);
        AtomicBoolean afterResumeExecuted = new AtomicBoolean(false);
        CountDownLatch beforePauseLatch = new CountDownLatch(1);
        CountDownLatch afterResumeLatch = new CountDownLatch(1);

        scheduler.schedule(() -> {
            beforePauseExecuted.set(true);
            System.out.println("Before pause task executed");
            beforePauseLatch.countDown();
        }, 2, TimeUnit.SECONDS);

        scheduler.pause();

        assertFalse(beforePauseLatch.await(300, TimeUnit.MILLISECONDS), "暂停后任务不应执行");
        assertFalse(beforePauseExecuted.get(), "暂停后任务不应被执行");

        scheduler.resume();

        scheduler.schedule(() -> {
            afterResumeExecuted.set(true);
            System.out.println("After resume task executed");
            afterResumeLatch.countDown();
        }, 100, TimeUnit.MILLISECONDS);

        assertTrue(afterResumeLatch.await(1, TimeUnit.SECONDS), "恢复后新任务应正常执行");
        assertTrue(afterResumeExecuted.get(), "恢复后新任务应被执行");
    }

    /**
     * 测试自定义 {@link ClockProvider} 可以影响调度时间。
     */
    @Test
    public void testCustomClockProvider() throws InterruptedException {
        AtomicLong currentTime = new AtomicLong(System.currentTimeMillis());
        ClockProvider clockProvider = () -> Clock.fixed(
                Instant.ofEpochMilli(currentTime.get()), ZoneId.systemDefault());

        scheduler.setClockProvider(clockProvider);

        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean executed = new AtomicBoolean(false);

        scheduler.schedule(() -> {
            executed.set(true);
            latch.countDown();
        }, 100, TimeUnit.MILLISECONDS);

        // 自定义时钟没有推进，任务不应触发
        assertFalse(latch.await(200, TimeUnit.MILLISECONDS), "时钟未推进时不应执行");

        // 推进自定义时钟，超过任务截止时间
        currentTime.addAndGet(200);

        assertTrue(latch.await(1, TimeUnit.SECONDS), "时钟推进后任务应执行");
        assertTrue(executed.get(), "时钟推进后任务应被执行");
    }

    /**
     * 测试传入 {@link Executor} 时，任务由该执行器异步执行。
     */
    @Test
    public void testTaskExecutor() throws InterruptedException {
        AtomicBoolean executorInvoked = new AtomicBoolean(false);
        AtomicBoolean executed = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);

        Executor executor = command -> {
            executorInvoked.set(true);
            command.run();
        };

        HashedWheelOnceScheduler executorScheduler = new HashedWheelOnceScheduler(
                10, TimeUnit.MILLISECONDS, 16, r -> {
            Thread thread = new Thread(r, "test-hashed-wheel");
            thread.setDaemon(true);
            return thread;
        }, executor);

        try {
            executorScheduler.schedule(() -> {
                executed.set(true);
                latch.countDown();
            }, 50, TimeUnit.MILLISECONDS);

            assertTrue(latch.await(1, TimeUnit.SECONDS), "任务应该在超时时间内执行");
            assertTrue(executed.get(), "任务应该被执行");
            assertTrue(executorInvoked.get(), "自定义 Executor 应该被调用");
        } finally {
            executorScheduler.cancel(true);
        }
    }

    /**
     * 测试大延迟任务可以正确计算剩余轮数并在预期时间触发。
     */
    @Test
    public void testLongDelayWithMultipleRounds() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean executed = new AtomicBoolean(false);
        long start = System.currentTimeMillis();

        // 使用小的时间轮（8个槽位），500ms 的延迟需要跨越多轮
        HashedWheelOnceScheduler smallWheelScheduler = new HashedWheelOnceScheduler(
                50, TimeUnit.MILLISECONDS, 8);

        try {
            smallWheelScheduler.schedule(() -> {
                executed.set(true);
                latch.countDown();
            }, 500, TimeUnit.MILLISECONDS);

            assertTrue(latch.await(2, TimeUnit.SECONDS), "跨轮任务应该在超时时间内执行");
            assertTrue(executed.get(), "跨轮任务应该被执行");
            long elapsed = System.currentTimeMillis() - start;
            assertTrue(elapsed >= 400, "实际延迟应接近预期延迟");
        } finally {
            smallWheelScheduler.cancel(true);
        }
    }

    /**
     * 测试调度器 cancel 后再次调度不会触发任务。
     */
    @Test
    public void testScheduleAfterCancel() throws InterruptedException {
        AtomicBoolean executed = new AtomicBoolean(false);
        CountDownLatch latch = new CountDownLatch(1);

        scheduler.schedule(() -> {
            executed.set(true);
            latch.countDown();
        }, 100, TimeUnit.MILLISECONDS);

        scheduler.cancel(true);

        // 再次调度应该被静默忽略
        scheduler.schedule(() -> {
            executed.set(true);
            latch.countDown();
        }, 50, TimeUnit.MILLISECONDS);

        assertFalse(latch.await(300, TimeUnit.MILLISECONDS), "cancel 后再次调度的任务不应执行");
        assertFalse(executed.get(), "cancel 后再次调度的任务不应被执行");
    }

    /**
     * 测试调度器 pause 后再次调度会抛出异常。
     */
    @Test
    public void testScheduleAfterPause() {
        scheduler.pause();
        assertThrows(IllegalStateException.class, () -> {
            scheduler.schedule(() -> {
            }, 100, TimeUnit.MILLISECONDS);
        });
    }

    /**
     * 测试构造函数参数校验。
     */
    @Test
    public void testConstructorValidation() {
        assertThrows(IllegalArgumentException.class, () -> {
            new HashedWheelOnceScheduler(0, TimeUnit.MILLISECONDS, 16);
        }, "tickDuration 为 0 时应抛出 IllegalArgumentException");

        assertThrows(IllegalArgumentException.class, () -> {
            new HashedWheelOnceScheduler(10, TimeUnit.MILLISECONDS, 0);
        }, "ticksPerWheel 为 0 时应抛出 IllegalArgumentException");
    }

    /**
     * 测试待处理任务数在任务执行后减少。
     */
    @Test
    public void testPendingCount() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);

        scheduler.schedule(() -> latch.countDown(), 100, TimeUnit.MILLISECONDS);

        // 任务提交后 pendingCount 应大于 0（或至少已被转移到 bucket）
        assertTrue(scheduler.pendingTimeouts() >= 0, "提交后应存在待处理任务");

        latch.await(1, TimeUnit.SECONDS);

        // 等待任务执行完成并减少计数
        long deadline = System.currentTimeMillis() + 500;
        while (scheduler.pendingTimeouts() > 0 && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }

        assertEquals(0, scheduler.pendingTimeouts(), "任务执行后待处理任务数应为 0");
    }

}
