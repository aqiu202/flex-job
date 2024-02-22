package com.github.aqiu202.sched.server.http;

import io.netty.handler.codec.http.FullHttpResponse;

public interface HttpRequestHandler {
    FullHttpResponse handleRequest(ReadableHttpRequest request);
}
