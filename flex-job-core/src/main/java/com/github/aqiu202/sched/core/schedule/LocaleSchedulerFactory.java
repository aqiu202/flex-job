package com.github.aqiu202.sched.core.schedule;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LocaleSchedulerFactory extends AbstractSchedulerFactory<Scheduler> {

    public LocaleSchedulerFactory() {
        this(ScheduleTaskFactory.DEFAULT_WORKER_POOL_SIZE);
    }

    public LocaleSchedulerFactory(ExecutorService executor) {
        super(executor);
    }

    public LocaleSchedulerFactory(int nThreads) {
        super(Executors.newFixedThreadPool(nThreads));
    }

    @Override
    public Scheduler createScheduler(ExecutorService executor) {
        return new LocaleScheduler(executor);
    }

}
