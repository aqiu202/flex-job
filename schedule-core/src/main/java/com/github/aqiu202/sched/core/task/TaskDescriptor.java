package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.schedule.Task;
import com.github.aqiu202.sched.core.server.SafeResource;
import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;
import com.github.aqiu202.sched.core.util.StringUtils;

import java.util.Objects;

public final class TaskDescriptor implements SafeResource, Cloneable {

    public TaskDescriptor(JobDescriptor job, TriggerDescriptor trigger, String param) {
        this.job = job;
        this.trigger = trigger;
        this.param = param;
    }

    public TaskDescriptor(Task<?> task) {
        this.job = task.getJob().toDescriptor();
        this.trigger = task.getTrigger().toTriggerDescriptor();
        TaskParameters parameters = task.getParameters();
        if (parameters != null) {
            this.param = parameters.toJson();
        }
    }

    public TaskDescriptor(TaskDescriptor target) {
        this.id = target.id;
        this.name = target.name;
        this.param = target.param;
        this.job = target.job;
        this.trigger = target.trigger;
        this.paused = target.paused;
        this.valid = target.valid;
        this.available = target.available;
    }

    public TaskDescriptor() {
    }

    private String id;
    private String name;
    private String param;
    private JobDescriptor job;
    private TriggerDescriptor trigger;
    private boolean paused = true;
    private boolean valid = false;

    private boolean available;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParam() {
        return param;
    }

    public void setParam(String param) {
        this.param = param;
    }

    public JobDescriptor getJob() {
        return job;
    }

    public void setJob(JobDescriptor job) {
        this.job = job;
    }

    public TriggerDescriptor getTrigger() {
        return trigger;
    }

    public void setTrigger(TriggerDescriptor trigger) {
        this.trigger = trigger;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void merge(TaskDescriptor target) {
        if (StringUtils.isNotBlank(target.name)) {
            this.name = target.name;
        }
        if (StringUtils.isNotBlank(target.param)) {
            this.param = target.param;
        }
        this.paused = target.paused;
        this.valid = target.valid;
        JobDescriptor jd = target.getJob();
        if (jd != null) {
            this.job = jd;
        }
        TriggerDescriptor tgd = target.getTrigger();
        if (tgd != null) {
            this.trigger = tgd;
        }
        this.available = target.available;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskDescriptor that = (TaskDescriptor) o;
        return Objects.equals(job, that.job) && Objects.equals(trigger, that.trigger);
    }

    @Override
    public int hashCode() {
        return Objects.hash(job, trigger);
    }

    @Override
    public TaskDescriptor clone() {
        try {
            TaskDescriptor clone = (TaskDescriptor) super.clone();
            clone.setJob(clone.getJob().clone());
            clone.setTrigger(clone.getTrigger().clone());
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
