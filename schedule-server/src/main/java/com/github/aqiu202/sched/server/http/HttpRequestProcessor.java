package com.github.aqiu202.sched.server.http;

import io.netty.handler.codec.http.HttpResponse;

public interface HttpRequestProcessor {

    HttpResponse process(ReadableHttpRequest request);
}
