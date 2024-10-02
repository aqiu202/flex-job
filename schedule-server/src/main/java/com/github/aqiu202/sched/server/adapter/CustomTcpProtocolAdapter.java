package com.github.aqiu202.sched.server.adapter;

import com.github.aqiu202.sched.server.codec.ServerProtocolCodec;
import com.github.aqiu202.sched.server.net.ServerIdleHandler;
import com.github.aqiu202.sched.server.net.TcpServerProcessHandler;
import com.github.aqiu202.sched.trans.codec.TcpFrameCodec;
import com.github.aqiu202.sched.trans.handler.MessageProcessor;
import com.github.aqiu202.sched.trans.msg.MessageHeader;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPipeline;

public class CustomTcpProtocolAdapter implements ProtocolAdapter {
    private final MessageProcessor<RequestMessage> messageProcessor;

    public CustomTcpProtocolAdapter(MessageProcessor<RequestMessage> messageProcessor) {
        this.messageProcessor = messageProcessor;
    }

    @Override
    public boolean support(ByteBuf msg) {
        // 自定义TCP消息魔数，用于区分自定义协议
        int magic = msg.getInt(2);
        return MessageHeader.CUSTOM_PROTOCOL_MAGIC == magic;
    }

    @Override
    public void switchProtocol(ChannelHandlerContext channelHandlerContext) {
        ChannelPipeline pipeline = channelHandlerContext.pipeline();
        pipeline
                .addLast("IdleCheck", new ServerIdleHandler(this.messageProcessor))
                .addLast("TcpFrameCodec", new TcpFrameCodec())
                .addLast("ProtocolCodec", new ServerProtocolCodec())
                .addLast("TcpServerProcessHandler", new TcpServerProcessHandler(this.messageProcessor));
    }
}
