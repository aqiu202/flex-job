package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.util.StringUtils;

import java.util.Map;
import java.util.Objects;

public class SimpleTaskContext implements TaskContext {

    public SimpleTaskContext() {
    }

    public SimpleTaskContext(TaskDescriptor td) {
        this(td.getId(), td.getParam(), td.getJob());
    }

    public SimpleTaskContext(String taskId, String parameters, JobDescriptor job) {
        this.taskId = taskId;
        this.parameters = StringUtils.isNotBlank(parameters) ? new TaskParameters(parameters) : new TaskParameters();
        this.job = job;
    }

    public SimpleTaskContext(String taskId, Map<String, Object> parameters, JobDescriptor job) {
        this.taskId = taskId;
        this.parameters = new TaskParameters(parameters);
        this.job = job;
    }

    private String taskId;
    private TaskParameters parameters;
    private JobDescriptor job;

    @Override
    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    @Override
    public TaskParameters getTaskParameters() {
        return parameters;
    }

    @Override
    public void setTaskParameters(TaskParameters parameters) {
        this.parameters = parameters;
    }

    @Override
    public JobDescriptor getJob() {
        return job;
    }

    public void setJob(JobDescriptor job) {
        this.job = job;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        SimpleTaskContext that = (SimpleTaskContext) object;
        return Objects.equals(taskId, that.taskId) && Objects.equals(job, that.job);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId, job);
    }

    @Override
    public String toString() {
        return "TaskContext{" +
                "taskId='" + taskId + '\'' +
                ", taskParam=" + parameters +
                ", job=" + job +
                '}';
    }
}
