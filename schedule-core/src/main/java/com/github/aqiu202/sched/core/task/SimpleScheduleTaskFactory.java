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
    protected <T> ScheduleTask<T> createScheduleTask(String taskId, Job<T> job, Trigger trigger, TaskParameters parameters, ExecutorService executor) {
        ScheduledExecutorScheduleTask<T> task = new ScheduledExecutorScheduleTask<>(taskId, job, parameters, executor);
        task.setTrigger(trigger);
        return task;
    }

}
