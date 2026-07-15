package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;

import jakarta.annotation.Nonnull;

public interface Task<T, J extends Job<T>> {

    J getJob();

    Trigger getTrigger();

    TaskParameters getParameters();

    default boolean matched(@Nonnull TaskDescriptor td) {
        JobKey jobKey = JobKey.from(td.getJob().getKey());
        return this.matched(jobKey, td.getTrigger());
    }

    default boolean matched(@Nonnull JobKey jobKey, @Nonnull TriggerDescriptor triggerDescriptor) {
        return jobKey.equals(this.getJob().getKey()) && triggerDescriptor.equals(this.getTrigger().toTriggerDescriptor());
    }

    default boolean triggerMatched(@Nonnull TriggerDescriptor triggerDescriptor) {
        return triggerDescriptor.equals(this.getTrigger().toTriggerDescriptor());
    }

}
