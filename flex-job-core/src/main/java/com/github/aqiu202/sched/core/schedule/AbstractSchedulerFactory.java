package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.clock.SimpleClockWrapper;

import java.util.concurrent.ExecutorService;

public abstract class AbstractSchedulerFactory<S extends ScheduleTaskManager> extends SimpleClockWrapper implements SchedulerFactory<S> {

    private final ExecutorService executor;

    public AbstractSchedulerFactory(ExecutorService executor) {
        this.executor = executor;
    }

    public abstract S createScheduler(ExecutorService executor);

    @Override
    public S create() {
        ExecutorService executor = this.getExecutor();
        S scheduler = this.createScheduler(executor);
        this.fullClockProvider(scheduler.getScheduleTaskFactory());
        return scheduler;
    }

    protected ExecutorService getExecutor() {
        return this.executor;
    }

}
