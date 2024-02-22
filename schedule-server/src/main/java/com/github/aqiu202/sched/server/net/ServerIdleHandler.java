package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.trans.handler.MessageProcessor;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;

import java.util.concurrent.TimeUnit;

public class ServerIdleHandler extends IdleStateHandler {

    private final MessageProcessor<RequestMessage> messageProcessor;

    public ServerIdleHandler(MessageProcessor<RequestMessage> messageProcessor) {
        super(30, 0, 0, TimeUnit.SECONDS);
        this.messageProcessor = messageProcessor;
    }

    public ServerIdleHandler(long readerIdleTime, MessageProcessor<RequestMessage> messageProcessor) {
        super(readerIdleTime, 0, 0, TimeUnit.SECONDS);
        this.messageProcessor = messageProcessor;
    }

    @Override
    protected void channelIdle(ChannelHandlerContext ctx, IdleStateEvent evt) throws Exception {
        // 如果检测到到客户端的心跳超时，则关闭与客户端的连接
        if (evt == IdleStateEvent.FIRST_READER_IDLE_STATE_EVENT) {
            this.messageProcessor.processRemove(ctx);
            ctx.close();
            return;
        }
        super.channelIdle(ctx, evt);
    }
}
