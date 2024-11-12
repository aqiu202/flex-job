package com.github.aqiu202.sched.core.clock;

import java.time.Duration;
import java.time.ZonedDateTime;

public class RemoteClockProvider extends OffsetClockProvider {

    public static RemoteClockProvider sync(ZonedDateTime zonedDateTime) {
        RemoteClockProvider remoteClockProvider = new RemoteClockProvider();
        remoteClockProvider.offset(Duration.between(zonedDateTime, ZonedDateTime.now()));
        return remoteClockProvider;
    }

}
