package com.github.aqiu202.sched.trans.msg.simple;

import com.github.aqiu202.sched.trans.msg.OperationResult;

public class KeepaliveOperationResult extends OperationResult {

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
