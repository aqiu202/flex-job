package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.server.http.path.HttpPath;
import com.github.aqiu202.sched.server.http.path.PathMatcher;
import io.netty.handler.codec.http.HttpMethod;

import java.util.Collection;

public interface HttpRequestDispatcherStore {

    HttpRequestDispatcher findRequestDispatcher(ReadableHttpRequest request, PathMatcher pathMatcher);

    void addRequestHandler(HttpPath httpPath, HttpMethod httpMethod, MediaHttpRequestHandler requestHandler);

    void addRequestHandler(HttpPath httpPath, Collection<HttpMethod> httpMethods, MediaHttpRequestHandler requestHandler);

}
