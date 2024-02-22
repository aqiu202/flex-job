package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.server.http.path.HttpPath;
import io.netty.handler.codec.http.HttpResponse;
import javax.ws.rs.core.MediaType;

public interface MediaHttpRequestHandler extends HttpRequestProcessor {

    HttpPath getHttpPath();

    MediaType getMediaType();

    default boolean isCompatible(MediaType mediaType) {
        return this.getMediaType().isCompatible(mediaType);
    }

    HttpRequestProcessor getRequestProcessor();

    @Override
    default HttpResponse process(ReadableHttpRequest request) {
        return this.getRequestProcessor().process(request);
    }
}
