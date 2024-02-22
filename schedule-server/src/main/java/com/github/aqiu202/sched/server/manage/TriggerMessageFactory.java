package com.github.aqiu202.sched.server.manage;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.trans.msg.MessageHeader;
import com.github.aqiu202.sched.trans.msg.OperationCommand;
import com.github.aqiu202.sched.trans.msg.OperationResult;
import com.github.aqiu202.sched.trans.msg.ResponseMessage;
import com.github.aqiu202.sched.trans.msg.simple.TriggerOperationResult;

import java.util.Map;

public class TriggerMessageFactory {

    private final byte serializerMode;

    public TriggerMessageFactory(byte serializerMode) {
        this.serializerMode = serializerMode;
    }

    public byte getSerializerMode() {
        return serializerMode;
    }

    public ResponseMessage createMessage(ExecutionContext executionContext, Object param) {
        ResponseMessage responseMessage = new ResponseMessage();
        MessageHeader header = MessageHeader.create(this.getSerializerMode());
        long streamId = System.currentTimeMillis();
        header.setStreamId(streamId);
        header.setCommandCode(OperationCommand.trigger.getCommandCode());
        responseMessage.setHeader(header);
        responseMessage.setBody(this.createMessageBody(executionContext, param));
        return responseMessage;
    }

    protected OperationResult createMessageBody(ExecutionContext executionContext, Object param) {
        Map<String, Object> parameters = null;
        if (param instanceof TaskParameters) {
            parameters = ((TaskParameters) param).toMap();
        }
        return new TriggerOperationResult(
                executionContext,
                parameters
        );
    }
}
