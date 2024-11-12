package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.clock.SimpleClockWrapper;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.schedule.ExecutorOnceScheduler;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;
import com.github.aqiu202.sched.core.trigger.Trigger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public abstract class AbstractScheduleTaskFactory
        extends SimpleClockWrapper implements ScheduleTaskFactory {

    private final ExecutorService executor;

    /**
     * 调度的执行线程数
     */
    private int schedulerThreads = ExecutorOnceScheduler.DEFAULT_SCHEDULE_POOL_SIZE;

    @Override
    public int getSchedulerThreads() {
        return schedulerThreads;
    }

    @Override
    public void setSchedulerThreads(int schedulerThreads) {
        this.schedulerThreads = schedulerThreads;
    }

    public AbstractScheduleTaskFactory() {
        this(DEFAULT_WORKER_POOL_SIZE);
    }

    public AbstractScheduleTaskFactory(ExecutorService executor) {
        this.executor = executor;
    }

    public AbstractScheduleTaskFactory(int nThreads) {
        this(Executors.newFixedThreadPool(nThreads));
    }

    public ExecutorService getExecutor() {
        return executor;
    }

    @Override
    public <T, J extends Job<T>> ScheduleTask<T, J> create(String taskId, J job, Trigger trigger, TaskParameters parameters) {
        ScheduleTask<T,J> task = this.createScheduleTask(taskId, job, trigger, parameters, this.getExecutor());
        task.setOnceScheduler(this.createOnceScheduler());
        this.fullClockProvider(task);
        return task;
    }

    protected abstract <T, J extends Job<T>> ScheduleTask<T, J> createScheduleTask(String taskId, J job, Trigger trigger, TaskParameters parameters,
                                                              ExecutorService executor);

    protected OnceScheduler createOnceScheduler() {
        return new ExecutorOnceScheduler(this.getSchedulerThreads());
    }

}