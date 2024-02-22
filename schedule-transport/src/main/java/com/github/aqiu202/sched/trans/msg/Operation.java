package com.github.aqiu202.sched.trans.msg;

public interface Operation extends MessageBody {

    default OperationResult execute() {
        return new OperationResult().success();
    }
}
