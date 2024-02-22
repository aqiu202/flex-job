package com.github.aqiu202.sched.trans.codec;

import io.netty.handler.codec.LengthFieldPrepender;

public class TcpFrameEncoder extends LengthFieldPrepender {

    public TcpFrameEncoder() {
        this(2);
    }

    public TcpFrameEncoder(int lengthFieldLength) {
        super(lengthFieldLength);
    }
}
