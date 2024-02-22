package com.github.aqiu202.sched.server.codec;

import com.github.aqiu202.sched.trans.codec.MessageSerializeDecoder;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import java.util.List;

public class ServerProtocolDecoder extends MessageSerializeDecoder<ServerProtocolDecoder> {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) throws Exception {
        RequestMessage requestMessage = new RequestMessage();
        requestMessage.decode(msg, this.getMessageSerializerStore());
        out.add(requestMessage);
    }
}
