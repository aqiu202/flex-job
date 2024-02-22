package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.schedule.CallableExecutor;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.function.Supplier;

public class DefaultCallableExecutor implements CallableExecutor {

    public static final DefaultCallableExecutor INSTANCE = new DefaultCallableExecutor();

    @Override
    public <T> Future<T> execute(Callable<T> callable) {
        Supplier<T> supplier = () -> {
            try {
                return callable.call();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        return CompletableFuture.supplyAsync(supplier);
    }
}
