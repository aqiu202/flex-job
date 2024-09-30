package com.github.aqiu202.sched.trans.msg.simple;

import com.github.aqiu202.sched.trans.msg.Operation;

public class CommonOperation implements Operation {

    private String type;

    private byte[] data;

    @Override
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
