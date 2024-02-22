package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.clock.ClockProvider;
import com.github.aqiu202.sched.core.clock.SimpleClockWrapper;
import com.github.aqiu202.sched.core.clock.SystemClockProvider;
import com.github.aqiu202.sched.core.id.IdGenerator;
import com.github.aqiu202.sched.core.id.StringSnowFlakeIdGenerator;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.runtime.SimpleExecutionContext;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.schedule.CallableExecutor;
import com.github.aqiu202.sched.core.schedule.ExecutorOnceScheduler;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.trigger.SimpleTrigger;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.core.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public abstract class AbstractScheduleTask<T>
        extends SimpleClockWrapper implements ScheduleTask<T> {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected final Job<T> job;
    protected Trigger trigger;
    protected TaskParameters parameters;
    private volatile boolean first = true;
    private volatile boolean paused = false;
    private volatile boolean canceled = false;

    /**
     * 是否有效（超过期限的任务会置为无效）
     */
    private volatile boolean valid = true;
    private OnceScheduler onceScheduler = new ExecutorOnceScheduler();

    private final ExecutorService executor;
    private final String id;

    private static final IdGenerator<String> ID_GENERATOR = new StringSnowFlakeIdGenerator();

    protected AbstractScheduleTask(Job<T> job, TaskParameters parameters, ExecutorService executor) {
        this.job = job;
        this.parameters = parameters;
        this.executor = executor;
        this.id = ID_GENERATOR.nextId();
    }

    protected AbstractScheduleTask(String taskId, Job<T> job, TaskParameters parameters, ExecutorService executor) {
        this.id = StringUtils.isNotBlank(taskId) ? taskId : ID_GENERATOR.nextId();
        this.job = job;
        this.parameters = parameters;
        this.executor = executor;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public Job<T> getJob() {
        return job;
    }

    @Override
    public Trigger getTrigger() {
        return this.trigger;
    }

    public void setTrigger(Trigger trigger) {
        this.trigger = trigger;
    }

    @Override
    public TaskParameters getParameters() {
        return parameters;
    }

    @Override
    public void setParameters(TaskParameters parameters) {
        this.parameters = parameters;
    }

    @Override
    public void resetTrigger(Trigger trigger) {
        this.setTrigger(trigger);
    }

    @Override
    public boolean isExecuteImmediately() {
        return this.getTrigger().isImmediately();
    }

    @Override
    public boolean isValid() {
        return this.valid;
    }

    @Override
    public void setClockProvider(ClockProvider clockProvider) {
        super.setClockProvider(clockProvider);
        OnceScheduler onceScheduler = this.getOnceScheduler();
        if (onceScheduler != null) {
            onceScheduler.setClockProvider(clockProvider);
        }
    }

    @Override
    public ClockProvider getClockProvider() {
        ClockProvider clockProvider = super.getClockProvider();
        return Objects.isNull(clockProvider) ? SystemClockProvider.INSTANCE : clockProvider;
    }

    @Override
    public OnceScheduler getOnceScheduler() {
        return this.onceScheduler;
    }

    @Override
    public void setOnceScheduler(OnceScheduler onceScheduler) {
        this.onceScheduler = onceScheduler;
    }

    public ExecutorService getExecutor() {
        return executor;
    }

    @Override
    public CallableExecutor getCallableExecutor() {
        return this.getExecutor()::submit;
    }

    @Override
    public void start() {
        if (this.isCanceled()) {
            log.debug("任务已取消");
            return;
        }
        if (this.isPaused()) {
            log.debug("任务已暂停");
            return;
        }
        ExecutionContext firstExecutionContext = this.buildContext();
        this.run(firstExecutionContext);
    }

    public void run(ExecutionContext context) {
        try {
            Future<T> future = this.runForFuture(context);
            Object result;
            Trigger trigger = this.getTrigger();
            boolean fixedRate;
            if (trigger instanceof SimpleTrigger) {
                fixedRate = ((SimpleTrigger) trigger).isFixedRate();
            } else {
                fixedRate = true;
            }
            Clock clock = this.getClockProvider().get();
            String zoneId = this.getTrigger().getZoneId();
            if (StringUtils.isNotBlank(zoneId)) {
                clock = clock.withZone(ZoneId.of(zoneId));
            }
            if (fixedRate) {
                result = this.executeWithFixedRate(future, clock);
            } else {
                result = this.executeWithFixedDelay(future, clock);
            }
            if (future != null) {
                log.debug("执行结果：{}", result);
            }
        } catch (InterruptedException e) {
            // TODO 任务调度中断情况的处理
            log.error("任务调度期间，出现中断", e);
        } catch (Exception e) {
            // TODO 任务执行异常情况的处理
            log.error("定时任务执行异常", e);
        }
    }

    @Nullable
    public Future<T> runForFuture(ExecutionContext context) {
        Future<T> future = null;
        if (this.first) {
            this.first = false;
            if (this.isExecuteImmediately()) {
                future = this.runOnce(context);
            }
        } else {
            future = this.runOnce(context);
        }
        return future;
    }

    /**
     * 以固定的间隔执行（异步，任务的执行不会影响下次任务的执行时间）
     *
     * @param future 异步Future
     * @param clock  时钟
     */
    private T executeWithFixedRate(Future<T> future, Clock clock) throws ExecutionException, InterruptedException {
        ZonedDateTime nextExecutionTime = this.getNextExecutionTime(clock);
        this.doSchedule(this.buildContext(nextExecutionTime), nextExecutionTime);
        return this.doExecuteFuture(future);
    }

    /**
     * 以固定的延迟执行（同步，本次任务的执行时间，会影响下次任务的执行时间-根据执行时间推迟）
     *
     * @param future 异步Future
     * @param clock  时钟
     */
    private T executeWithFixedDelay(Future<T> future, Clock clock) throws ExecutionException, InterruptedException {
        T result = this.doExecuteFuture(future);
        ZonedDateTime nextExecutionTime = this.getNextExecutionTime(clock);
        this.doSchedule(this.buildContext(nextExecutionTime), nextExecutionTime);
        return result;
    }

    private ZonedDateTime getNextExecutionTime(Clock clock) {
        return this.getTrigger().nextExecutionTime(clock);
    }

    @Override
    public void pause() {
        if (!this.isPaused()) {
            this.paused = true;
            this.getOnceScheduler().pause();
            log.debug("任务:{}已暂停", this);
            this.clearTriggerCache();
        } else {
            log.debug("任务:{}，已经被暂停，无需再次操作", this);
        }
    }

    @Override
    public void resume() {
        if (!this.isPaused()) {
            log.debug("任务：{}，未暂停，无需恢复", this);
            return;
        }
        this.first = true;
        this.getOnceScheduler().resume();
        this.paused = false;
        this.start();
    }

    @Override
    public void invalid() {
        this.valid = false;
    }

    @Override
    public void restart() {
        if (!this.isCanceled()) {
            log.debug("任务：{}，未停止，无需重启", this);
            return;
        }
        this.canceled = false;
        this.first = true;
        this.getOnceScheduler().resume();
        this.start();
    }

    @Override
    public boolean isCanceled() {
        return this.canceled;
    }

    @Override
    public boolean isPaused() {
        return this.paused;
    }

    @Override
    public void cancel(boolean force) {
        if (!this.isCanceled()) {
            log.debug("任务:{}正在被取消，是否强制：{}", this, force);
            this.getOnceScheduler().cancel(force);
            this.canceled = true;
            this.clearTriggerCache();
        } else {
            log.debug("任务:{}，已经被取消，无需再次操作", this);
        }
    }

    private T doExecuteFuture(@Nullable Future<T> future) throws ExecutionException, InterruptedException {
        // 任务第一次执行且未配置立即执行时，future为null，跳过即可
        if (future != null) {
            return future.get();
        }
        return null;
    }

    private void doSchedule(ExecutionContext context, ZonedDateTime zonedDateTime) {
        // 如果时间为空，则表示该任务已经过期
        if (zonedDateTime == null) {
            this.invalid();
            log.debug("任务:{}已经超时，自动停止", this);
            this.cancel();
        } else {
            log.debug("安排任务:{}下次执行计划：{}", this.getId(), zonedDateTime);
            this.getOnceScheduler().doSchedule(
                    new SimpleTaskExecutionRunnable(context, this::run), zonedDateTime);
        }
    }

    /**
     * 去掉trigger的缓存（例如SimpleTrigger）
     */
    protected void clearTriggerCache() {
        if (this.trigger instanceof SimpleTrigger) {
            ((SimpleTrigger) this.trigger).resetQueue();
        }
    }

    @Override
    public ExecutionContext buildContext(TaskParameters params, ZonedDateTime executionTime) {
        SimpleTaskContext taskContext = new SimpleTaskContext();
        taskContext.setTaskId(this.getId());
        taskContext.setJob(this.getJob().toDescriptor());
        taskContext.setTaskParameters(this.getParameters());
        return new SimpleExecutionContext(taskContext, params, executionTime);
    }

    @Override
    public String toString() {
        return "AbstractScheduleTask{" +
                "job=" + job.getKey() +
                ", trigger=" + trigger.toTriggerDescriptor() +
                ", paused=" + paused +
                ", canceled=" + canceled +
                '}';
    }
}
