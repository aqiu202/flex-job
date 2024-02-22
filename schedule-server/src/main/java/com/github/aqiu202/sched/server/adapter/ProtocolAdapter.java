package com.github.aqiu202.sched.server.adapter;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

public interface ProtocolAdapter {

    boolean support(ByteBuf msg);

    void switchProtocol(ChannelHandlerContext channelHandlerContext);
}
