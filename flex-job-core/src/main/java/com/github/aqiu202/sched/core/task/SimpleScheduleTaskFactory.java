package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.trigger.Trigger;

import java.util.concurrent.ExecutorService;

public class SimpleScheduleTaskFactory extends AbstractScheduleTaskFactory {
    public SimpleScheduleTaskFactory() {
    }

    public SimpleScheduleTaskFactory(ExecutorService executor) {
        super(executor);
    }

    public SimpleScheduleTaskFactory(int nThreads) {
        super(nThreads);
    }

    @Override
    protected <T,J extends Job<T>> ScheduleTask<T,J> createScheduleTask(String taskId, J job, Trigger trigger, TaskParameters parameters, ExecutorService executor) {
        PooledScheduleTask<T,J> task = new PooledScheduleTask<>(taskId, job, parameters, executor);
        task.setTrigger(trigger);
        return task;
    }

}
