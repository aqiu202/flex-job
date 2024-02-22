package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import java.util.function.Consumer;

public class ConsumeFunction implements JobFunction<Object> {


    private final Consumer<ExecutionContext> consumer;

    public ConsumeFunction(Consumer<ExecutionContext> consumer) {
        this.consumer = consumer;
    }

    @Override
    public Object apply(ExecutionContext t) {
        if (this.consumer != null) {
            this.consumer.accept(t);
        }
        return null;
    }
}
