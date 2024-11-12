package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;

public class RegisterOperation extends ClientDescriptor implements MessageContent {

    public RegisterOperation(ClientDescriptor client) {
        this.name = client.getName();
        this.weight = client.getWeight();
        this.jobs = client.getJobs();
        this.initializedTasks = client.getInitializedTasks();
    }

    public RegisterOperation() {
    }

    private String name = "application";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
