package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.runtime.Partition;
import com.github.aqiu202.sched.core.task.SimpleTaskContext;
import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.runtime.SimpleExecutionContext;
import com.github.aqiu202.sched.core.runtime.TaskParameters;

import java.time.ZonedDateTime;
import java.util.Map;

public class TriggerOperation implements MessageContent {

    public TriggerOperation(ExecutionContext executionContext, Map<String, Object> parameters) {
        this.partition = executionContext.getPartition();
        this.executionId = executionContext.getExecutionId();
        TaskContext taskContext = executionContext.getTaskContext();
        this.taskId = taskContext.getTaskId();
        this.taskParameters = taskContext.getTaskParameters().toMap();
        this.job = taskContext.getJob();
        this.parameters = parameters;
        this.executeTime = executionContext.getExecutionTime();
    }

    public TriggerOperation() {
    }

    private Partition partition;
    private String executionId;
    private String taskId;
    private JobDescriptor job;
    private Map<String, Object> taskParameters;
    private Map<String, Object> parameters;
    private ZonedDateTime executeTime;

    public String getJobId() {
        JobDescriptor job = this.getJob();
        if (job != null) {
            return job.getId();
        }
        return null;
    }

    public String getExecutionId() {
        return executionId;
    }

    public void setExecutionId(String executionId) {
        this.executionId = executionId;
    }

    public Partition getPartition() {
        return partition;
    }

    public void setPartition(Partition partition) {
        this.partition = partition;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public JobDescriptor getJob() {
        return job;
    }

    public void setJob(JobDescriptor job) {
        this.job = job;
    }

    public Map<String, Object> getTaskParameters() {
        return taskParameters;
    }

    public void setTaskParameters(Map<String, Object> taskParameters) {
        this.taskParameters = taskParameters;
    }

    public Map<String, Object> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }

    public ZonedDateTime getExecuteTime() {
        return executeTime;
    }

    public TriggerOperation setExecuteTime(ZonedDateTime executeTime) {
        this.executeTime = executeTime;
        return this;
    }

    public ExecutionContext toExecutionContext() {
        TaskContext taskContext = new SimpleTaskContext(this.getTaskId(), this.getTaskParameters(), this.getJob());
        TaskParameters taskParameters = new TaskParameters(this.getParameters());
        return new SimpleExecutionContext(this.getExecutionId(), taskContext,
                taskParameters, this.getExecuteTime(), this.getPartition());
    }

    @Override
    public String toString() {
        return "TriggerOperation{" +
                "executionId='" + executionId + '\'' +
                ", taskId='" + taskId + '\'' +
                ", job=" + job +
                ", taskParameters=" + taskParameters +
                ", parameters=" + parameters +
                ", executeTime=" + executeTime +
                "} ";
    }
}
