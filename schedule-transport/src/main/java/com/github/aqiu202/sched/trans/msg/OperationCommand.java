package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.sched.trans.msg.simple.*;
import com.github.aqiu202.sched.trans.msg.simple.*;

public enum OperationCommand {

    register(1, RegisterOperation.class, RegisterOperationResult.class),
    keepalive(2, KeepaliveOperation.class, KeepaliveOperationResult.class),
    unregister(3, UnregisterOperation.class, UnregisterOperationResult.class),
    trigger(4, null, TriggerOperationResult.class),
    triggerReply(5, TriggerReplyOperation.class, OperationResult.class),
    clientNotify(6, ClientNotifyOperation.class, null),
    initializeTasks(7, InitializeTasksOperation.class, null),
    confirm(8, ConfirmOperation.class, null);

    private final int commandCode;
    private final Class<? extends Operation> requestClass;
    private final Class<? extends OperationResult> responseClass;

    OperationCommand(int commandCode, Class<? extends Operation> requestClass,
                     Class<? extends OperationResult> responseClass) {
        this.commandCode = commandCode;
        this.requestClass = requestClass;
        this.responseClass = responseClass;
    }

    public static OperationCommand fromOperation(Operation operation) {
        for (OperationCommand value : OperationCommand.values()) {
            if (operation.getClass().equals(value.requestClass)) {
                return value;
            }
        }
        return OperationCommand.keepalive;
    }

    public static OperationCommand fromCommandCode(int commandCode) {
        for (OperationCommand value : OperationCommand.values()) {
            if (commandCode == value.commandCode) {
                return value;
            }
        }
        return OperationCommand.keepalive;
    }

    public int getCommandCode() {
        return commandCode;
    }

    public Class<? extends Operation> getRequestClass() {
        return requestClass;
    }

    public Class<? extends OperationResult> getResponseClass() {
        return responseClass;
    }
}
