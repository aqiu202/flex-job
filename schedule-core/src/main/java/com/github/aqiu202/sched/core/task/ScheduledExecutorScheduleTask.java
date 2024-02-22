package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.TaskParameters;

import java.util.concurrent.ExecutorService;

public class ScheduledExecutorScheduleTask<T> extends AbstractScheduleTask<T> {

    public ScheduledExecutorScheduleTask(Job<T> job, TaskParameters parameters, ExecutorService executor) {
        super(job, parameters, executor);
    }

    public ScheduledExecutorScheduleTask(String taskId, Job<T> job, TaskParameters parameters, ExecutorService executor) {
        super(taskId, job, parameters, executor);
    }
}
