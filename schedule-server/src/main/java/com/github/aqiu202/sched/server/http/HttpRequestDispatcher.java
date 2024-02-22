package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.server.http.path.HttpPath;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpResponse;

public interface HttpRequestDispatcher {

    void addHandler(HttpMethod httpMethod, MediaHttpRequestHandler requestHandler) throws RepeatHandlerException;

    HttpResponse dispatchRequest(ReadableHttpRequest request);

    MediaHttpRequestHandler findRequestHandler(ReadableHttpRequest request);

    HttpPath getHttpPath();
}
