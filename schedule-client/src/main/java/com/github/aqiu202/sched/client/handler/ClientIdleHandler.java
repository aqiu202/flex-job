package com.github.aqiu202.sched.client.handler;

import io.netty.handler.timeout.IdleStateHandler;

import java.util.concurrent.TimeUnit;

public class ClientIdleHandler extends IdleStateHandler {
    public ClientIdleHandler() {
        super(0, 10, 0, TimeUnit.SECONDS);
    }

    public ClientIdleHandler(long writerIdleTime) {
        super(0, writerIdleTime, 0, TimeUnit.SECONDS);
    }
}
