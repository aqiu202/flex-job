package com.github.aqiu202.sched.trans.msg.simple;


import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.OperationResult;

public class KeepaliveOperation implements Operation {

    public KeepaliveOperation() {
        this.time = System.currentTimeMillis();
    }

    private long time;
    private String clientName;

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    @Override
    public OperationResult execute() {
        return new KeepaliveOperationResult().success();
    }
}
