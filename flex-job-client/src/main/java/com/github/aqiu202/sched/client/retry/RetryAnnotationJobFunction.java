package com.github.aqiu202.sched.client.retry;


import com.github.aqiu202.sched.client.anno.Retry;
import com.github.aqiu202.sched.core.job.JobFunction;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import jakarta.annotation.Nonnull;

public class RetryAnnotationJobFunction<T> extends RetryAnnotationFunction<ExecutionContext, T> implements JobFunction<T> {

    public RetryAnnotationJobFunction(@Nonnull JobFunction<T> function, @Nonnull Retry retry) {
        super(function, retry);
    }

}
