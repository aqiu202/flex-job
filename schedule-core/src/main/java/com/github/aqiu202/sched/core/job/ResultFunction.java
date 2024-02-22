package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import java.util.concurrent.Callable;

public class ResultFunction<T> implements JobFunction<T> {

    private final Callable<T> callable;

    public ResultFunction(Callable<T> callable) {
        this.callable = callable;
    }

    @Override
    public T apply(ExecutionContext param) {
        try {
            this.callable.call();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}
