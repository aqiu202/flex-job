package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;

public class ClientNotifyOperation implements MessageContent {

    public ClientNotifyOperation() {
    }

    private String clientId;
    private String taskName;
    private String taskId;
    private String message;

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

}
