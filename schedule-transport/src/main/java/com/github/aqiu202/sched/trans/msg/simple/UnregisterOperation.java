package com.github.aqiu202.sched.trans.msg.simple;


import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.OperationResult;

import java.util.List;

public class UnregisterOperation extends CommonOperation {

    private String clientName;
    private List<TriggerOperationResult> unExecutedTasks;

    public String getClientName() {
        return clientName;
    }

    public UnregisterOperation setClientName(String clientName) {
        this.clientName = clientName;
        return this;
    }

    public List<TriggerOperationResult> getUnExecutedTasks() {
        return unExecutedTasks;
    }

    public void setUnExecutedTasks(List<TriggerOperationResult> unExecutedTasks) {
        this.unExecutedTasks = unExecutedTasks;
    }

    @Override
    public OperationResult execute() {
        return new UnregisterOperationResult().success();
    }
}
