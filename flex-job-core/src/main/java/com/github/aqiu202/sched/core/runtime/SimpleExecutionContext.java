package com.github.aqiu202.sched.core.runtime;

import com.github.aqiu202.flex.core.id.IdGenerator;
import com.github.aqiu202.flex.core.id.StringSnowFlakeIdGenerator;
import com.github.aqiu202.sched.core.task.ImmutableTaskContext;
import com.github.aqiu202.sched.core.task.TaskContext;

import jakarta.annotation.Nonnull;
import java.time.ZonedDateTime;

public class SimpleExecutionContext implements ExecutionContext {

    private static final IdGenerator<String> ID_GENERATOR = new StringSnowFlakeIdGenerator();

    private final TaskContext taskContext;
    private final TaskParameters parameters;
    private final String executionId;
    private final ZonedDateTime executionTime;
    private TaskParameters mergedParameters;
    private final Partition partition;

    public SimpleExecutionContext(TaskContext taskContext, ZonedDateTime executionTime) {
        this(taskContext, new TaskParameters(), executionTime);
    }

    public SimpleExecutionContext(TaskContext taskContext, TaskParameters parameters, ZonedDateTime executionTime) {
        this(ID_GENERATOR.nextId(), taskContext, parameters, executionTime);
    }

    public SimpleExecutionContext(String executionId, TaskContext taskContext, TaskParameters parameters, ZonedDateTime executionTime) {
        this(executionId, taskContext, parameters, executionTime, Partition.ALL);
    }

    public SimpleExecutionContext(String executionId, TaskContext taskContext, TaskParameters parameters, ZonedDateTime executionTime, Partition partition) {
        this.executionId = executionId;
        this.taskContext = new ImmutableTaskContext(taskContext);
        this.parameters = parameters;
        this.executionTime = executionTime;
        this.partition = partition;
    }

    @Override
    public Partition getPartition() {
        return partition;
    }

    public String getExecutionId() {
        return executionId;
    }

    @Override
    public TaskContext getTaskContext() {
        return this.taskContext;
    }

    @Nonnull
    @Override
    public TaskParameters getParameters() {
        return this.parameters;
    }

    @Override
    public ZonedDateTime getExecutionTime() {
        return executionTime;
    }

    @Override
    public TaskParameters getMergedParameters() {
        if (this.mergedParameters == null) {
            TaskParameters taskParameters = this.taskContext.getTaskParameters();
            if (taskParameters == null) {
                taskParameters = this.parameters;
            } else if (this.parameters != null) {
                taskParameters = new TaskParameters(taskParameters.toMap());
                taskParameters.merge(this.parameters);
            }
            if (taskParameters == null) {
                taskParameters = new TaskParameters();
            }
            this.mergedParameters = taskParameters;
        }
        return this.mergedParameters;
    }

    @Override
    public ExecutionContext withPartition(Partition partition) {
        return new SimpleExecutionContext(this.executionId,
                this.taskContext, this.parameters, this.executionTime, partition);
    }
}
