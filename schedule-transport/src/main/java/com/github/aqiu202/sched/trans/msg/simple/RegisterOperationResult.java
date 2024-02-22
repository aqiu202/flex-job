package com.github.aqiu202.sched.trans.msg.simple;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.trans.msg.OperationResult;

import java.util.List;

public class RegisterOperationResult extends OperationResult {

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
