package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.sched.trans.msg.simple.CommonOperation;

public class OperationResult extends CommonOperation {

    private boolean success;

    public boolean isSuccess() {
        return success;
    }

    public OperationResult setSuccess(boolean success) {
        this.success = success;
        return this;
    }

    public OperationResult success() {
        return this.setSuccess(true);
    }

    public OperationResult fail() {
        return this.setSuccess(false);
    }

    @Override
    public String toString() {
        return "OperationResult{" +
                "result=" + success +
                '}';
    }
}
