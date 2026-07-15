package com.github.aqiu202.sched.core.runtime;

import com.github.aqiu202.sched.core.task.TaskContext;

import jakarta.annotation.Nonnull;
import java.time.ZonedDateTime;
import java.util.Map;

public interface ExecutionContext {

    Partition getPartition();

    String getExecutionId();

    TaskContext getTaskContext();

    ZonedDateTime getExecutionTime();

    @Nonnull
    TaskParameters getParameters();

    TaskParameters getMergedParameters();

    default void addParameter(String key, Object value) {
        this.getParameters().set(key, value);
    }

    default void addParameters(Map<String, Object> parameters) {
        this.getParameters().addAll(parameters);
    }

    default boolean hasParameters() {
        return !this.getParameters().isEmpty();
    }

    ExecutionContext withPartition(Partition partition);
}
