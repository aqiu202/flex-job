package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.runtime.TaskParameters;

import java.util.Collections;

public class ImmutableTaskContext extends SimpleTaskContext {

    private final TaskContext proxy;

    public ImmutableTaskContext(TaskContext context) {
        this.proxy = context;
    }

    @Override
    public String getTaskId() {
        return this.proxy.getTaskId();
    }

    @Override
    public void setTaskId(String taskId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public TaskParameters getTaskParameters() {
        TaskParameters taskParam = this.proxy.getTaskParameters();
        return new TaskParameters(Collections.unmodifiableMap(taskParam.toMap()));
    }

    @Override
    public void setTaskParameters(TaskParameters taskParam) {
        throw new UnsupportedOperationException();
    }

    @Override
    public JobDescriptor getJob() {
        return this.proxy.getJob().clone();
    }

    @Override
    public void setJob(JobDescriptor jd) {
        throw new UnsupportedOperationException();
    }
}
