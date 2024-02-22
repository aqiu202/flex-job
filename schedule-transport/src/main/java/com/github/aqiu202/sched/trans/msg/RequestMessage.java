package com.github.aqiu202.sched.trans.msg;

public class RequestMessage extends Message<Operation> {

    public RequestMessage() {}

    public RequestMessage(long streamId, Operation operation, byte serializerMode) {
        MessageHeader header = MessageHeader.create(serializerMode);
        header.setStreamId(streamId);
        header.setCommandCode(OperationCommand.fromOperation(operation).getCommandCode());
        this.setHeader(header);
        this.setBody(operation);
    }

    @Override
    public Class<? extends Operation> getBodyClass(int commandCode) {
        return OperationCommand.fromCommandCode(commandCode).getRequestClass();
    }
}
