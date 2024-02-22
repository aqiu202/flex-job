package com.github.aqiu202.sched.client;

import com.github.aqiu202.sched.trans.server.ServerAddress;
import com.github.aqiu202.sched.trans.endpoint.AutoShutdownEndpoint;
import com.github.aqiu202.sched.trans.log.LoggerCustomizer;

public interface ScheduleClient extends AutoShutdownEndpoint, LoggerCustomizer {

    default void connect(ServerAddress serverAddress) {
        this.doConnect(serverAddress);
    }

    void doConnect(ServerAddress serverAddress);
}
