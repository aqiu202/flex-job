package com.github.aqiu202.sched.core.client;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.schedule.Task;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.server.SafeResource;
import com.github.aqiu202.sched.core.server.ServerAddress;

import java.util.List;

public interface ScheduleJobClient extends WeightedObject, SafeResource {

    String getName();

    ServerAddress getWebEndpoint();

    default TaskDescriptor addInitializedTask(Task<?> task) {
        TaskDescriptor descriptor = new TaskDescriptor(task);
        this.getInitializedTasks().add(descriptor);
        return descriptor;
    }

    default JobDescriptor addJob(Job<?> job) {
        JobDescriptor descriptor = job.toDescriptor();
        this.getJobs().add(descriptor);
        return descriptor;
    }

    List<JobDescriptor> getJobs();

    List<TaskDescriptor> getInitializedTasks();

}
