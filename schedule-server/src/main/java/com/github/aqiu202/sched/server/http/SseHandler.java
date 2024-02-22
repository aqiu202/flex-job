package com.github.aqiu202.sched.server.http;

import io.netty.channel.ChannelHandlerContext;

public interface SseHandler {

    ChannelHandlerContext getChannelContext();

    void sendMessage(String message);

    void close();

    default boolean matchChannelContext(ChannelHandlerContext channelContext) {
        return channelContext == this.getChannelContext();
    }
}
