package com.github.aqiu202.sched.trans.endpoint;

public interface AutoShutdownEndpoint extends Endpoint {
    default void listenShutdown() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
    }
}
