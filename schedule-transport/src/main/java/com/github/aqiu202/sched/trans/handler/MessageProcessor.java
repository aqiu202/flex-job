package com.github.aqiu202.sched.trans.handler;

import io.netty.channel.ChannelHandlerContext;

public interface MessageProcessor<T> {

    /**
     * 接收到消息时，处理消息
     * @param ctx 上下文
     * @param msg 消息体
     */
    void processMessage(ChannelHandlerContext ctx, T msg);

    /**
     * 连接断开时的处理
     * @param ctx 上下文
     */
    void processRemove(ChannelHandlerContext ctx);
}
