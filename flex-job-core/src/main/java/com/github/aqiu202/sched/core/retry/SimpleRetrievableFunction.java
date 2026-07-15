package com.github.aqiu202.sched.core.retry;

import jakarta.annotation.Nonnull;
import java.util.function.Function;

public class SimpleRetrievableFunction<S, T> implements RetrievableFunction<S, T> {

    public SimpleRetrievableFunction(@Nonnull Function<S, T> function) {
        this.function = function;
    }

    public SimpleRetrievableFunction(@Nonnull Function<S, T> function, int maxTryTimes) {
        this(function);
        this.maxTryTimes = maxTryTimes;
    }

    private final Function<S, T> function;
    private int maxTryTimes = 3;
    private long tryDelay = 0;

    @Nonnull
    @Override
    public Function<S, T> getFunction() {
        return this.function;
    }

    public SimpleRetrievableFunction<S, T> setMaxTryTimes(int maxTryTimes) {
        this.maxTryTimes = maxTryTimes;
        return this;
    }

    public SimpleRetrievableFunction<S, T> setTryDelay(long tryDelay) {
        this.tryDelay = tryDelay;
        return this;
    }

    @Override
    public int getMaxTryTimes() {
        return this.maxTryTimes;
    }

    @Override
    public long getDelay() {
        return this.tryDelay;
    }
}
