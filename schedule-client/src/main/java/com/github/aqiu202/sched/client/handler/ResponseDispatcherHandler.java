package com.github.aqiu202.sched.client.handler;

import com.github.aqiu202.sched.client.tcp.OperationResultFutureMap;
import com.github.aqiu202.sched.trans.handler.MessageProcessor;
import com.github.aqiu202.sched.trans.msg.ResponseMessage;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class ResponseDispatcherHandler extends SimpleChannelInboundHandler<ResponseMessage> {

    private final OperationResultFutureMap operationResultFutureMap;
    private final MessageProcessor<ResponseMessage> messageProcessor;

    public ResponseDispatcherHandler(OperationResultFutureMap operationResultFutureMap,
                                     MessageProcessor<ResponseMessage> messageProcessor) {
        this.operationResultFutureMap = operationResultFutureMap;
        this.messageProcessor = messageProcessor;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ResponseMessage msg) throws Exception {
        this.messageProcessor.processMessage(ctx, msg);
        operationResultFutureMap.set(msg.getHeader().uniqueKey(), msg.getBody());
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception {
        this.messageProcessor.processRemove(ctx);
        super.handlerRemoved(ctx);
    }
}
