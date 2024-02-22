package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.server.adapter.ProtocolAdapter;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.util.Arrays;
import java.util.List;

public class CustomPortUnificationServerHandler extends ByteToMessageDecoder {

    private final List<ProtocolAdapter> protocolAdapters;

    public CustomPortUnificationServerHandler(List<ProtocolAdapter> protocolAdapters) {
        this.protocolAdapters = protocolAdapters;
    }

    public CustomPortUnificationServerHandler(ProtocolAdapter... protocolAdapters) {
        this(Arrays.asList(protocolAdapters));
    }

    @Override
    protected void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        // Will use the first five bytes to detect a protocol.
        if (byteBuf.readableBytes() < 5) {
            return;
        }
        ProtocolAdapter supporedProtocolAdapter = null;
        for (ProtocolAdapter protocolAdapter : this.protocolAdapters) {
            if (protocolAdapter.support(byteBuf)) {
                supporedProtocolAdapter = protocolAdapter;
            }
        }
        if (supporedProtocolAdapter != null) {
            supporedProtocolAdapter.switchProtocol(channelHandlerContext);
            channelHandlerContext.pipeline().remove(this);
        }
    }

}
