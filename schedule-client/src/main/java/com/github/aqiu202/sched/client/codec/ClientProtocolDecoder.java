package com.github.aqiu202.sched.client.codec;

import com.github.aqiu202.sched.trans.codec.MessageSerializeDecoder;
import com.github.aqiu202.sched.trans.msg.ResponseMessage;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;

import java.util.List;

public class ClientProtocolDecoder extends MessageSerializeDecoder<ClientProtocolDecoder> {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) throws Exception {
        ResponseMessage responseMessage = new ResponseMessage();
        responseMessage.decode(msg, this.getMessageSerializerStore());
        out.add(responseMessage);
    }
}
