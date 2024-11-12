package com.github.aqiu202.sched.core.schedule;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;

@FunctionalInterface
public interface CallableExecutor {

    <T> Future<T> execute(Callable<T> callable);
}
