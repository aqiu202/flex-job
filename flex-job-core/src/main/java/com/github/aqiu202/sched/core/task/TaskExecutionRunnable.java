package com.github.aqiu202.sched.core.task;

import javax.annotation.Nonnull;

public interface TaskExecutionRunnable extends Runnable {

    @Nonnull
    Runnable getRunnable();

    @Override
    default void run() {
        this.getRunnable().run();
    }
}
