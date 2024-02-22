package com.github.aqiu202.sched.trans.msg;

public class ResponseMessage extends Message<OperationResult> {
    @Override
    public Class<? extends OperationResult> getBodyClass(int commandCode) {
        return OperationCommand.fromCommandCode(commandCode).getResponseClass();
    }
}
