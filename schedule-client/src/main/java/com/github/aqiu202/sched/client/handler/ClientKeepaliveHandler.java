package com.github.aqiu202.sched.client.handler;

import com.github.aqiu202.sched.trans.msg.RequestMessage;
import com.github.aqiu202.sched.trans.msg.simple.KeepaliveOperation;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.timeout.IdleStateEvent;

@ChannelHandler.Sharable
public class ClientKeepaliveHandler extends ChannelDuplexHandler {

    private final String clientName;
    private final byte serializerMode;

    public ClientKeepaliveHandler(String clientName, byte serializerMode) {
        this.clientName = clientName;
        this.serializerMode = serializerMode;
    }

    public byte getSerializerMode() {
        return serializerMode;
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt == IdleStateEvent.FIRST_WRITER_IDLE_STATE_EVENT) {
            KeepaliveOperation keepaliveOperation = new KeepaliveOperation();
            keepaliveOperation.setClientName(this.clientName);
            RequestMessage requestMessage = new RequestMessage(this.createStreamId(), keepaliveOperation, this.getSerializerMode());
            ctx.writeAndFlush(requestMessage);
        }
        super.userEventTriggered(ctx, evt);
    }

    protected long createStreamId() {
        return System.currentTimeMillis();
    }
}
