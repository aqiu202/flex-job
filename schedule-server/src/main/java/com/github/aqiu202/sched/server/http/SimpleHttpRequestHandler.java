package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.server.http.path.HttpPath;

import javax.ws.rs.core.MediaType;

public class SimpleHttpRequestHandler implements MediaHttpRequestHandler {

    private final HttpPath httpPath;
    private final MediaType mediaType;
    private final HttpRequestProcessor requestProcessor;

    public SimpleHttpRequestHandler(HttpPath httpPath, MediaType mediaType, HttpRequestProcessor requestProcessor) {
        this.httpPath = httpPath;
        this.mediaType = mediaType;
        this.requestProcessor = requestProcessor;
    }

    @Override
    public HttpPath getHttpPath() {
        return httpPath;
    }

    @Override
    public MediaType getMediaType() {
        return mediaType;
    }

    @Override
    public HttpRequestProcessor getRequestProcessor() {
        return requestProcessor;
    }
}
