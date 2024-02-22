package com.github.aqiu202.sched.core.clock;

import java.time.Clock;
import java.util.function.Supplier;

@FunctionalInterface
public interface ClockProvider extends Supplier<Clock> {
}
