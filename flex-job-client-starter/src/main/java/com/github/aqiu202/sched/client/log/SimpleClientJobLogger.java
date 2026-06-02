package com.github.aqiu202.sched.client.log;

import com.github.aqiu202.flex.core.msg.MessageContent;
import com.github.aqiu202.sched.client.ScheduleJobClient;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.trans.msg.ClientNotifyOperation;

public class SimpleClientJobLogger implements ClientJobLogger {

    public SimpleClientJobLogger(ScheduleJobClient client, ExecutionContext context) {
        this.client = client;
        this.context = context;
    }

    private final ScheduleJobClient client;
    private final ExecutionContext context;

    @Override
    public void log(String msg) {
        if (this.client != null) {
            this.client.sendMessage(this.buildMessageContent(msg));
        }
    }

    protected MessageContent buildMessageContent(String msg) {
        ClientNotifyOperation messageContent = new ClientNotifyOperation();
        messageContent.setMessage(msg);
        messageContent.setClientId(this.client.getId());
        String taskId = this.context.getTaskContext().getTaskId();
        messageContent.setTaskId(taskId);
        return messageContent;
    }
}
