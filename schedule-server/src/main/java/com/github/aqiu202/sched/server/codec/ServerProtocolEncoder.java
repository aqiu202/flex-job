package com.github.aqiu202.sched.server.codec;

import com.github.aqiu202.sched.trans.codec.MessageSerializeEncoder;
import com.github.aqiu202.sched.trans.msg.ResponseMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import java.util.List;

public class ServerProtocolEncoder extends MessageSerializeEncoder<ResponseMessage, ServerProtocolEncoder> {
    @Override
    protected void encode(ChannelHandlerContext ctx, ResponseMessage msg, List<Object> out) throws Exception {
        ByteBuf byteBuf = ctx.alloc().buffer();
        msg.encode(byteBuf, this.getMessageSerializerStore());
        out.add(byteBuf);
    }
}
