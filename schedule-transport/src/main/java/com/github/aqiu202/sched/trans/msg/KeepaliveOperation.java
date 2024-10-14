package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;

public class KeepaliveOperation implements MessageContent {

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

}
