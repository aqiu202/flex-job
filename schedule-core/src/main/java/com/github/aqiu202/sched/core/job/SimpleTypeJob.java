package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.key.JobKey;

import java.util.function.Consumer;
import java.util.function.Function;

public class SimpleTypeJob<T> implements Job<T> {

    public SimpleTypeJob(JobKey key, JobFunction<T> function) {
        this(key, function, null);
    }

    public SimpleTypeJob(JobKey key, JobFunction<T> function, String description) {
        this.key = key;
        this.function = function;
        this.description = description;
    }

    protected final JobKey key;
    protected final JobFunction<T> function;
    protected final String description;
    protected Function<Object, Boolean> beforeHook;
    protected Consumer<T> afterHook;

    @Override
    public JobKey getKey() {
        return key;
    }

    @Override
    public JobFunction<T> getFunction() {
        return this.function;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void onBeforeHook(Function<Object, Boolean> beforeHook) {
        this.beforeHook = beforeHook;
    }

    @Override
    public Function<Object, Boolean> getBeforeHook() {
        return this.beforeHook;
    }

    @Override
    public Consumer<T> getAfterHook() {
        return afterHook;
    }

    @Override
    public void onAfterHook(Consumer<T> afterHook) {
        this.afterHook = afterHook;
    }
}
