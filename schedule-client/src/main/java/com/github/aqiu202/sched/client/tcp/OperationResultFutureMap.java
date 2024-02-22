package com.github.aqiu202.sched.client.tcp;

import com.github.aqiu202.sched.trans.msg.FutureMap;
import com.github.aqiu202.sched.trans.msg.OperationResult;
import io.netty.util.concurrent.Promise;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class OperationResultFutureMap implements FutureMap<String, OperationResult> {

    private final ConcurrentMap<String, Promise<OperationResult>> futureMap = new ConcurrentHashMap<>();

    @Override
    public ConcurrentMap<String, Promise<OperationResult>> getFutures() {
        return this.futureMap;
    }
}
