package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;
import com.github.aqiu202.sched.core.job.JobDescriptor;

import java.util.List;

public class RegisterOperationResult implements MessageContent {

    private List<JobDescriptor> serverJobDescriptors;

    public RegisterOperationResult() {
    }

    public RegisterOperationResult(List<JobDescriptor> jds) {
        this.serverJobDescriptors = jds;
    }

    public void setServerJobDescriptors(List<JobDescriptor> jds) {
        this.serverJobDescriptors = jds;
    }

    public List<JobDescriptor> getServerJobDescriptors() {
        return serverJobDescriptors;
    }
}
