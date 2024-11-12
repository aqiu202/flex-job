package com.github.aqiu202.sched.server.data;

import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;

public class ModifyTask {
    private String taskId;
    private String taskName;
    private String param;
    private TriggerDescriptor trigger;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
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
