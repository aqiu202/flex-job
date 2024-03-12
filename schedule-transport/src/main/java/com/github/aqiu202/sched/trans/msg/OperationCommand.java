package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.sched.trans.msg.simple.*;

public enum OperationCommand {

    register(Operation.CODE_REGISTER, RegisterOperation.class, RegisterOperationResult.class),
    keepalive(Operation.CODE_KEEPALIVE, KeepaliveOperation.class, KeepaliveOperationResult.class),
    unregister(Operation.CODE_UNREGISTER, UnregisterOperation.class, UnregisterOperationResult.class),
    trigger(Operation.CODE_TRIGGER, null, TriggerOperationResult.class),
    triggerReply(Operation.CODE_TRIGGER_REPLY, TriggerReplyOperation.class, OperationResult.class),
    clientNotify(Operation.CODE_CLIENT_NOTIFY, ClientNotifyOperation.class, null),
    initializeTasks(Operation.CODE_INITIALIZE_TASKS, InitializeTasksOperation.class, null),
    confirm(Operation.CODE_CONFIRM, ConfirmOperation.class, null);

    public final int commandCode;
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
