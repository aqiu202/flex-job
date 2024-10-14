package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;

public class KeepaliveOperationResult implements MessageContent {

    public KeepaliveOperationResult() {
        this.time = System.currentTimeMillis();
    }

    private long time;

    public long getTime() {
        return time;
    }

    public KeepaliveOperationResult setTime(long time) {
        this.time = time;
        return this;
    }
}
