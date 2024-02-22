package com.github.aqiu202.sched.server.schedule;

import com.github.aqiu202.sched.core.task.SimpleScheduleTaskFactory;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.server.job.ServerJob;

import java.util.concurrent.ExecutorService;

public class SimpleServerScheduleTaskFactory extends SimpleScheduleTaskFactory {

    public SimpleServerScheduleTaskFactory() {
    }

    public SimpleServerScheduleTaskFactory(ExecutorService executor) {
        super(executor);
    }

    @Override
    protected <T> ScheduleTask<T> createScheduleTask(String taskId, Job<T> job, Trigger trigger, TaskParameters parameters, ExecutorService executor) {
        if (job instanceof ServerJob) {
            ServerJob serverJob = (ServerJob) job;
            ServerScheduleTask task = new ServerScheduleTask(taskId, serverJob, parameters, executor);
            task.setTrigger(trigger);
            return (ScheduleTask<T>) task;
        }
        return super.createScheduleTask(taskId, job, trigger, parameters, executor);
    }


}
