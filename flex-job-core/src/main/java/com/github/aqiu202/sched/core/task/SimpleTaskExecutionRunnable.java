package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import jakarta.annotation.Nonnull;
import java.util.function.Consumer;

public class SimpleTaskExecutionRunnable implements TaskExecutionRunnable {

    private final Runnable runnable;

    public SimpleTaskExecutionRunnable(ExecutionContext executionContext, Consumer<ExecutionContext> consumer) {
        this.runnable = () -> consumer.accept(executionContext);
    }

    @Nonnull
    @Override
    public Runnable getRunnable() {
        return runnable;
    }
}
