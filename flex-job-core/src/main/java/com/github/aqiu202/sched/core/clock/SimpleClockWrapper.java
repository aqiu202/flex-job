package com.github.aqiu202.sched.core.clock;

public class SimpleClockWrapper implements ClockWrapper {
    protected ClockProvider clockProvider;

    @Override
    public ClockProvider getClockProvider() {
        return clockProvider;
    }

    @Override
    public void setClockProvider(ClockProvider clockProvider) {
        this.clockProvider = clockProvider;
    }

}
