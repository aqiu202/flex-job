package com.github.aqiu202.sched.client.codec;

import com.github.aqiu202.sched.trans.codec.MessageSerializeEncoder;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import java.util.List;

public class ClientProtocolEncoder extends MessageSerializeEncoder<RequestMessage, ClientProtocolEncoder> {
    @Override
    protected void encode(ChannelHandlerContext ctx, RequestMessage msg, List<Object> out) throws Exception {
        ByteBuf byteBuf = ctx.alloc().buffer();
        msg.encode(byteBuf, this.getMessageSerializerStore());
        out.add(byteBuf);
    }
}
