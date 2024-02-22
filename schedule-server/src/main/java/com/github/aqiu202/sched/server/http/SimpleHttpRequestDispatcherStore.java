package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.server.http.path.PathMatcher;
import com.github.aqiu202.sched.server.http.path.HttpPath;
import io.netty.handler.codec.http.HttpMethod;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class SimpleHttpRequestDispatcherStore implements HttpRequestDispatcherStore {

    private final Map<HttpPath, HttpRequestDispatcher> dispatcherMap = new LinkedHashMap<>();

    @Override
    public HttpRequestDispatcher findRequestDispatcher(ReadableHttpRequest request, PathMatcher pathMatcher) {
        for (Map.Entry<HttpPath, HttpRequestDispatcher> entry : dispatcherMap.entrySet()) {
            if (pathMatcher.match(entry.getKey(), request.getRelativePath())) {
                return entry.getValue();
            }
        }
        return null;
    }

    @Override
    public void addRequestHandler(HttpPath httpPath, HttpMethod httpMethod, MediaHttpRequestHandler requestHandler) {
        this.dispatcherMap.compute(httpPath, (k, v) -> {
            if (v == null) {
                v = new SimpleHttpRequestDispatcher(k);
            }
            v.addHandler(httpMethod, requestHandler);
            return v;
        });
    }

    @Override
    public void addRequestHandler(HttpPath httpPath, Collection<HttpMethod> httpMethods, MediaHttpRequestHandler requestHandler) {
        httpMethods.forEach(httpMethod -> this.addRequestHandler(httpPath, httpMethod, requestHandler));
    }

}
