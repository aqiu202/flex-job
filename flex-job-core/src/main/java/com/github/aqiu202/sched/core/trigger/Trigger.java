package com.github.aqiu202.sched.core.trigger;


import java.time.Clock;
import java.time.ZonedDateTime;

public interface Trigger {

    ZonedDateTime nextExecutionTime(Clock clock);

    default String getZoneId() {
        return null;
    }

    TriggerDescriptor toTriggerDescriptor();

    default boolean isImmediately() {
        return false;
    }

}
