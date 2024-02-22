package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import java.util.function.Function;

public interface JobFunction<T> extends Function<ExecutionContext, T> {
}
