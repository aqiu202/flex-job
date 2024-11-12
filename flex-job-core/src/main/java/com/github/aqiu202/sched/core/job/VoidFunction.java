package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;

public class VoidFunction implements JobFunction<Object> {

    private final Runnable runnable;

    public VoidFunction(Runnable runnable) {
        this.runnable = runnable;
    }

    @Override
    public Object apply(ExecutionContext param) {
        this.runnable.run();
        return null;
    }
}
