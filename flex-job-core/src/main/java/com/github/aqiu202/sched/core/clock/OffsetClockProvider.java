package com.github.aqiu202.sched.core.clock;

import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class OffsetClockProvider implements ClockProvider {

    protected Duration offset;

    private volatile Clock systemClock;

    public static OffsetClockProvider of(Duration offset) {
        OffsetClockProvider provider = new OffsetClockProvider();
        return provider.offset(offset);
    }

    public OffsetClockProvider offset(Duration offset) {
        this.offset = offset;
        return this;
    }

    public OffsetClockProvider offset(long offset, TimeUnit timeUnit) {
        return this.offset(Duration.ofNanos(timeUnit.toNanos(offset)));
    }

    @Override
    public Clock get() {
        if (this.systemClock == null) {
            synchronized (this) {
                if (this.systemClock == null) {
                    this.systemClock = Clock.systemDefaultZone();
                }
            }
        }
        return Clock.offset(this.systemClock, this.offset);
    }
}
