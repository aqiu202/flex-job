package com.github.aqiu202.sched.trans.msg;


import com.github.aqiu202.flex.core.msg.MessageContent;

import java.util.List;

public class UnregisterOperation implements MessageContent {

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

}
