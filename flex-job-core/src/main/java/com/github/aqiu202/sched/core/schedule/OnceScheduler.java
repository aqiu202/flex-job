package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.clock.ClockProvider;
import com.github.aqiu202.sched.core.clock.ClockWrapper;
import com.github.aqiu202.sched.core.clock.SystemClockProvider;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public interface OnceScheduler extends ClockWrapper {

    void schedule(Runnable runnable, long delay, TimeUnit timeUnit);

    default void schedule(Runnable runnable, Duration delay) {
        schedule(runnable, delay.toMillis(), TimeUnit.MILLISECONDS);
    }

    default void schedule(Runnable runnable, ZonedDateTime zonedDateTime) {
        ClockProvider clockProvider = this.getClockProvider();
        if (Objects.isNull(clockProvider)) {
            clockProvider = SystemClockProvider.INSTANCE;
        }
        schedule(runnable,
                zonedDateTime.toInstant().toEpochMilli() - clockProvider.get().millis(),
                TimeUnit.MILLISECONDS);
    }

    default void doSchedule(Runnable runnable, ZonedDateTime zonedDateTime) {
        if (this.isPaused()) {
            return;
        }
        this.schedule(runnable, zonedDateTime);
    }

    void pause();

    void resume();

    boolean isPaused();

    boolean isCanceled();

    void cancel(boolean forceCancel);

    default void cancel() {
        this.cancel(false);
    }

}
