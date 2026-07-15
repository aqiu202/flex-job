package com.github.aqiu202.sched.core.schedule;

import jakarta.annotation.Nonnull;
import java.util.concurrent.ExecutorService;

public class LocaleScheduler extends AbstractScheduler implements Scheduler {

    public LocaleScheduler() {
        super();
    }

    public LocaleScheduler(@Nonnull ScheduleTaskFactory scheduleTaskFactory) {
        super(scheduleTaskFactory);
    }

    public LocaleScheduler(ExecutorService executor) {
        super(executor);
    }

    public LocaleScheduler(int nThreads) {
        super(nThreads);
    }
}
