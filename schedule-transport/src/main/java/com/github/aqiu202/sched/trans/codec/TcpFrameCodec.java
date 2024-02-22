package com.github.aqiu202.sched.trans.codec;

import io.netty.channel.CombinedChannelDuplexHandler;

public class TcpFrameCodec extends CombinedChannelDuplexHandler<TcpFrameDecoder, TcpFrameEncoder> {
    public TcpFrameCodec() {
        this(new TcpFrameDecoder(), new TcpFrameEncoder());
    }

    public TcpFrameCodec(int maxFrameLength, int lengthFieldOffset, int lengthFieldLength, int lengthAdjustment,
                         int initialBytesToStrip) {
        this(new TcpFrameDecoder(maxFrameLength, lengthFieldOffset, lengthFieldLength, lengthAdjustment,
                        initialBytesToStrip),
                new TcpFrameEncoder(lengthFieldLength));
    }

    public TcpFrameCodec(TcpFrameDecoder inboundHandler, TcpFrameEncoder outboundHandler) {
        super(inboundHandler, outboundHandler);
    }
}
