package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.clock.ClockWrapper;

public interface SchedulerFactory<S> extends ClockWrapper {

    S create();

}
