package com.github.aqiu202.sched.server.data;

import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;

public class NewTask {
    private String jobId;
    private String taskName;
    private String param;
    private TriggerDescriptor trigger;

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getParam() {
        return param;
    }

    public void setParam(String param) {
        this.param = param;
    }

    public TriggerDescriptor getTrigger() {
        return trigger;
    }

    public void setTrigger(TriggerDescriptor trigger) {
        this.trigger = trigger;
    }
}
