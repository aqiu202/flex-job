package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.core.util.CollectionUtils;
import com.github.aqiu202.sched.server.http.path.HttpPath;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpResponse;

import javax.ws.rs.core.MediaType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SimpleHttpRequestDispatcher implements HttpRequestDispatcher {

    protected final Map<HttpMethod, List<MediaHttpRequestHandler>> requestHandlerMap = new ConcurrentHashMap<>();

    private final HttpPath httpPath;

    public SimpleHttpRequestDispatcher(HttpPath httpPath) {
        this.httpPath = httpPath;
    }

    @Override
    public HttpPath getHttpPath() {
        return httpPath;
    }

    @Override
    public void addHandler(HttpMethod httpMethod, MediaHttpRequestHandler requestHandler) throws RepeatHandlerException {
        List<MediaHttpRequestHandler> handlers = this.requestHandlerMap.get(httpMethod);
        if (handlers != null) {
            for (MediaHttpRequestHandler handler : handlers) {
                MediaType mediaType = requestHandler.getMediaType();
                if (handler.isCompatible(mediaType)) {
                    throw new RepeatHandlerException(String.format("handler重复-[%s]-[%s]", httpMethod, mediaType));
                }
            }
            handlers.add(requestHandler);
        } else {
            handlers = new ArrayList<>();
            handlers.add(requestHandler);
            this.requestHandlerMap.put(httpMethod, handlers);
        }
    }


    @Override
    public HttpResponse dispatchRequest(ReadableHttpRequest request) {
        MediaHttpRequestHandler matchedRequestHandler = this.findRequestHandler(request);
        if (matchedRequestHandler == null) {
            throw new HttpMethodNotSupportedException(String.format("Method [%s] NotSupport,没有匹配的HttpRequestHandler", request.getMethod().name()));
        }
        return matchedRequestHandler.process(request);
    }

    @Override
    public MediaHttpRequestHandler findRequestHandler(ReadableHttpRequest request) {
        List<MediaHttpRequestHandler> httpRequestHandlers = this.requestHandlerMap.get(request.getMethod());
        if (CollectionUtils.isEmpty(httpRequestHandlers)) {
            return null;
        }
        return httpRequestHandlers.stream()
                .filter(handler -> handler.isCompatible(request.getMediaType()))
                .findFirst().orElse(null);
    }

}
