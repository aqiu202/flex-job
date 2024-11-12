package com.github.aqiu202.sched.core.clock;

import java.time.Clock;

public class SystemClockProvider implements ClockProvider {

    public static final SystemClockProvider INSTANCE = new SystemClockProvider();

    private SystemClockProvider() {
    }

    private static volatile Clock clock;

    @Override
    public Clock get() {
        if (clock == null) {
            synchronized (SystemClockProvider.class) {
                if (clock == null) {
                    clock = Clock.systemDefaultZone();
                }
            }
        }
        return clock;
    }
}
