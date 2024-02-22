package com.github.aqiu202.sched.trans.msg.simple;

import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;

public class InitializeTask {

    public InitializeTask() {
    }

    public InitializeTask(String jobId, TriggerDescriptor trigger, String parameters) {
        this.jobId = jobId;
        this.trigger = trigger;
        this.parameters = parameters;
    }

    private String jobId;
    private TriggerDescriptor trigger;
    private String parameters;

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public TriggerDescriptor getTrigger() {
        return trigger;
    }

    public void setTrigger(TriggerDescriptor trigger) {
        this.trigger = trigger;
    }

    public String getParameters() {
        return parameters;
    }

    public void setParameters(String parameters) {
        this.parameters = parameters;
    }

    @Override
    public String toString() {
        return "InitializeTask{" +
                "jobId='" + jobId + '\'' +
                ", trigger=" + trigger +
                '}';
    }
}
