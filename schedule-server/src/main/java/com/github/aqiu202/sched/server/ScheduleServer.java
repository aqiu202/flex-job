package com.github.aqiu202.sched.server;

import com.github.aqiu202.sched.trans.log.LoggerCustomizer;
import com.github.aqiu202.sched.trans.endpoint.AutoShutdownEndpoint;

public interface ScheduleServer extends AutoShutdownEndpoint, LoggerCustomizer {
    int DEFAULT_PORT = 9099;

    default void bind() {
        this.bind(DEFAULT_PORT);
    }

    void bind(int port);

    default void start(int port) {
        this.bind(port);
        this.start();
    }

    default void start() {
        this.doStart();
    }

    void doStart();

}
