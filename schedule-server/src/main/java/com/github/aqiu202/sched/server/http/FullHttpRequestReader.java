package com.github.aqiu202.sched.server.http;

import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.FullHttpRequest;

public class FullHttpRequestReader {

    public ReadableHttpRequest read(ChannelHandlerContext ctx, String contextPath, FullHttpRequest request) {
        return new SimpleReadableHttpRequest(ctx, contextPath, request);
    }
}
