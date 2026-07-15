package com.github.aqiu202.sched.core.retry;

import com.github.aqiu202.sched.core.job.JobFunction;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import jakarta.annotation.Nonnull;

public class SimpleRetrievableJobFunction<T> extends SimpleRetrievableFunction<ExecutionContext, T> implements JobFunction<T> {

    public SimpleRetrievableJobFunction(@Nonnull JobFunction<T> function) {
        super(function);
    }

    public SimpleRetrievableJobFunction(@Nonnull JobFunction<T> function, int maxTryTimes) {
        super(function, maxTryTimes);
    }

}
