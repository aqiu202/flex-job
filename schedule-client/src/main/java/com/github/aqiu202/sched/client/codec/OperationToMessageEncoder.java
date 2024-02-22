package com.github.aqiu202.sched.client.codec;

import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;

import java.util.List;

public class OperationToMessageEncoder extends MessageToMessageEncoder<Operation> {

    private final byte serializerMode;

    public OperationToMessageEncoder(byte serializerMode) {
        this.serializerMode = serializerMode;
    }

    public byte getSerializerMode() {
        return serializerMode;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, Operation msg, List<Object> out) throws Exception {
        RequestMessage requestMessage = new RequestMessage(System.currentTimeMillis(), msg, this.getSerializerMode());
        out.add(requestMessage);
    }
}
