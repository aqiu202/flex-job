package com.github.aqiu202.sched.client.retry;


import com.github.aqiu202.sched.client.anno.Retry;
import com.github.aqiu202.sched.core.retry.RetrievableFunction;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public class RetryAnnotationFunction<S, T> implements RetrievableFunction<S, T> {

    public RetryAnnotationFunction(@Nonnull Function<S, T> function, @Nonnull Retry retry) {
        this.function = function;
        this.retry = retry;
    }

    private final Function<S, T> function;
    private final Retry retry;

    @Nonnull
    @Override
    public Function<S, T> getFunction() {
        return this.function;
    }

    @Override
    public int getMaxTryTimes() {
        return this.retry.value();
    }

    @Override
    public Collection<Class<? extends Throwable>> include() {
        return Arrays.asList(this.retry.include());
    }

    @Override
    public Collection<Class<? extends Throwable>> exclude() {
        return Arrays.asList(this.retry.exclude());
    }

    @Override
    public long getDelay() {
        return this.retry.delay();
    }

    @Override
    public TimeUnit getDelayTimeUnit() {
        return this.retry.delayTimeUnit();
    }
}
