package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.clock.ClockWrapper;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.core.runtime.TaskParameters;

public interface ScheduleTaskFactory extends ClockWrapper {

    int DEFAULT_WORKER_POOL_SIZE = Runtime.getRuntime().availableProcessors() * 2;

    default <T> ScheduleTask<T> create(Task<T> task) {
        return this.create(task.getJob(), task.getTrigger(), task.getParameters());
    }

    default <T> ScheduleTask<T> create(Job<T> job, Trigger trigger, TaskParameters parameters) {
        return this.create(null, job, trigger, parameters);
    }

    <T> ScheduleTask<T> create(String taskId, Job<T> job, Trigger trigger, TaskParameters parameters);

    int getSchedulerThreads();

    void setSchedulerThreads(int schedulerThreads);
}
