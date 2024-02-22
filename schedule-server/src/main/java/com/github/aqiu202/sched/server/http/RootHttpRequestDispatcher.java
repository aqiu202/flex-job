package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.server.http.path.PathMatcher;
import com.github.aqiu202.sched.server.http.path.HttpPath;
import com.github.aqiu202.sched.server.http.path.SimplePathMatcher;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpResponse;

import javax.ws.rs.NotFoundException;
import java.util.Collection;

public class RootHttpRequestDispatcher {

    private final FullHttpRequestReader httpRequestReader = new FullHttpRequestReader();
    private final HttpRequestDispatcherStore dispatcherStore = new SimpleHttpRequestDispatcherStore();
    private PathMatcher pathMatcher = new SimplePathMatcher();

    private final String contextPath;

    public RootHttpRequestDispatcher(String contextPath) {
        this.contextPath = contextPath;
    }

    public String getContextPath() {
        return contextPath;
    }

    public PathMatcher getPathMatcher() {
        return pathMatcher;
    }

    public void setPathMatcher(PathMatcher pathMatcher) {
        this.pathMatcher = pathMatcher;
    }

    public void addMediaHttpRequestHandler(HttpPath httpPath, HttpMethod httpMethod, MediaHttpRequestHandler requestDispatcher) {
        this.dispatcherStore.addRequestHandler(httpPath, httpMethod, requestDispatcher);
    }

    public void addMediaHttpRequestHandler(HttpPath httpPath, Collection<HttpMethod> httpMethods, MediaHttpRequestHandler requestDispatcher) {
        this.dispatcherStore.addRequestHandler(httpPath, httpMethods, requestDispatcher);
    }

    public HttpResponse dispatchRequest(ChannelHandlerContext ctx, FullHttpRequest request) {
        String contextPath = this.getContextPath();
        ReadableHttpRequest readableHttpRequest = this.httpRequestReader.read(ctx, contextPath, request);
        if (!readableHttpRequest.getPath().startsWith(contextPath)) {
            throw new NotFoundException(String.format("没有匹配的HttpRequestDispatcher，请求需要contextPath[%s]", contextPath));
        }
        HttpRequestDispatcher matchedRequestDispatcher = this.findHttpRequestDispatcher(readableHttpRequest);
        if (matchedRequestDispatcher == null) {
            throw new NotFoundException("没有匹配的HttpRequestDispatcher");
        }
        return matchedRequestDispatcher.dispatchRequest(readableHttpRequest);
    }

    protected HttpRequestDispatcher findHttpRequestDispatcher(ReadableHttpRequest request) {
        return this.dispatcherStore.findRequestDispatcher(request, this.pathMatcher);
    }
}
