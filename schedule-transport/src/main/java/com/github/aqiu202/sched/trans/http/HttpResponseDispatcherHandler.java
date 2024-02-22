package com.github.aqiu202.sched.trans.http;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.FullHttpResponse;

public class HttpResponseDispatcherHandler extends SimpleChannelInboundHandler<FullHttpResponse> {

    private final HttpResponseFutureMap responseFutureMap;

    public HttpResponseDispatcherHandler(HttpResponseFutureMap responseFutureMap) {
        this.responseFutureMap = responseFutureMap;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpResponse msg) throws Exception {
        this.responseFutureMap.set(ctx.channel().id().asLongText(), msg.copy());
    }

}
