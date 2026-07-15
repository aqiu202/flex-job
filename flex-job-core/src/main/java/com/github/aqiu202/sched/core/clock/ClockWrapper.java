package com.github.aqiu202.sched.core.clock;

import jakarta.annotation.Nonnull;
import java.util.Objects;

public interface ClockWrapper {

    ClockProvider getClockProvider();

    void setClockProvider(ClockProvider clockProvider);

    default void fullClockProvider(@Nonnull ClockWrapper clockWrapper) {
        ClockProvider clockProvider = this.getClockProvider();
        if (Objects.nonNull(clockProvider)) {
            clockWrapper.setClockProvider(clockProvider);
        }
    }
}
