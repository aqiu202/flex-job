package com.github.aqiu202.sched.trans.codec;

import io.netty.handler.codec.LengthFieldBasedFrameDecoder;

public class TcpFrameDecoder extends LengthFieldBasedFrameDecoder {

    public TcpFrameDecoder() {
        this(Integer.MAX_VALUE, 0, 2, 0, 2);
    }

    public TcpFrameDecoder(int maxFrameLength, int lengthFieldOffset, int lengthFieldLength, int lengthAdjustment,
                           int initialBytesToStrip) {
        super(maxFrameLength, lengthFieldOffset, lengthFieldLength, lengthAdjustment, initialBytesToStrip);
    }
}
