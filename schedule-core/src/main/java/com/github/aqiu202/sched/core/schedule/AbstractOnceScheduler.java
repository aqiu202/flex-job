package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.clock.SimpleClockWrapper;

public abstract class AbstractOnceScheduler extends SimpleClockWrapper implements OnceScheduler {

    protected volatile boolean paused;

    @Override
    public boolean isPaused() {
        return this.paused;
    }
}
