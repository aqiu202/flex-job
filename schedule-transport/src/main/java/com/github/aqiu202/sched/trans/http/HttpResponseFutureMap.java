package com.github.aqiu202.sched.trans.http;

import com.github.aqiu202.sched.trans.msg.FutureMap;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.util.concurrent.Promise;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class HttpResponseFutureMap implements FutureMap<String, FullHttpResponse> {

    private final ConcurrentMap<String, Promise<FullHttpResponse>> futures = new ConcurrentHashMap<>();

    @Override
    public ConcurrentMap<String, Promise<FullHttpResponse>> getFutures() {
        return this.futures;
    }
}
