package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.TaskParameters;

import java.util.concurrent.ExecutorService;

public class PooledScheduleTask<T,J extends Job<T>> extends AbstractScheduleTask<T,J> {

    public PooledScheduleTask(J job, TaskParameters parameters, ExecutorService executor) {
        super(job, parameters, executor);
    }

    public PooledScheduleTask(String taskId, J job, TaskParameters parameters, ExecutorService executor) {
        super(taskId, job, parameters, executor);
    }
}
