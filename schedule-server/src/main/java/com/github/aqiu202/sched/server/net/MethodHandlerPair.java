package com.github.aqiu202.sched.server.net;

import java.lang.reflect.Method;

public class MethodHandlerPair {
    private final Method method;
    private final RpcHandler rpcHandler;

    public MethodHandlerPair(Method method, RpcHandler rpcHandler) {
        this.method = method;
        this.rpcHandler = rpcHandler;
    }

    public Method getMethod() {
        return method;
    }

    public RpcHandler getRpcHandler() {
        return rpcHandler;
    }
}
