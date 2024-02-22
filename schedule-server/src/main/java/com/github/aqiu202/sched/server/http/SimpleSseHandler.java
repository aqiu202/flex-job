package com.github.aqiu202.sched.server.http;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.DefaultHttpContent;
import io.netty.handler.codec.http.HttpContent;

import java.nio.charset.StandardCharsets;

public class SimpleSseHandler implements SseHandler {

    private final ChannelHandlerContext channelContext;

    public SimpleSseHandler(ChannelHandlerContext channelContext) {
        this.channelContext = channelContext;
    }

    @Override
    public ChannelHandlerContext getChannelContext() {
        return this.channelContext;
    }

    @Override
    public void sendMessage(String message) {
        ChannelHandlerContext channelContext = this.getChannelContext();
        channelContext.writeAndFlush(this.buildHttpMsg(message));
    }

    @Override
    public void close() {
        this.getChannelContext().close();
    }

    private HttpContent buildHttpMsg(String data) {
        return this.buildResponse(this.buildMsg(data));
    }

    protected String buildMsg(String data) {
        return String.format("event:message\ndata:%s\n\n", data);
    }

    private HttpContent buildResponse(String content) {
        return new DefaultHttpContent(Unpooled.copiedBuffer(content, StandardCharsets.UTF_8));
    }

}
