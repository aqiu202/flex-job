package com.github.aqiu202.sched.trans.msg.simple;

import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.OperationResult;
import com.github.aqiu202.sched.trans.client.AbstractScheduleJobClient;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;

public class RegisterOperation extends AbstractScheduleJobClient extends CommonOperation, ScheduleJobClient {

    public RegisterOperation(ScheduleJobClient client) {
        this.name = client.getName();
        this.weight = client.getWeight();
        this.webEndpoint = client.getWebEndpoint();
        this.jobs = client.getJobs();
        this.initializedTasks = client.getInitializedTasks();
    }

    public RegisterOperation() {
    }

    private String name = "application";

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public OperationResult execute() {
        return new RegisterOperationResult(this.getJobs()).success();
    }
}
