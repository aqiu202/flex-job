package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.trans.handler.MessageProcessor;
import com.github.aqiu202.sched.trans.msg.*;
import com.github.aqiu202.sched.trans.msg.*;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class TcpServerProcessHandler extends SimpleChannelInboundHandler<RequestMessage> {

    private final MessageProcessor<RequestMessage> messageProcessor;

    public TcpServerProcessHandler(MessageProcessor<RequestMessage> messageProcessor) {
        this.messageProcessor = messageProcessor;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RequestMessage msg) throws Exception {
        this.messageProcessor.processMessage(ctx, msg);
        Operation body = msg.getBody();
        OperationResult response = body.execute();
        if (response != null) {
            MessageHeader header = msg.getHeader();
            ResponseMessage responseMessage = new ResponseMessage();
            responseMessage.setHeader(header);
            responseMessage.setBody(response);
            ctx.writeAndFlush(responseMessage);
        }
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        this.messageProcessor.processRemove(ctx);
        super.handlerRemoved(ctx);
    }
}
