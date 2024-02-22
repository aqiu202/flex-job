package com.github.aqiu202.sched.trans.client;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.trans.server.ServerAddress;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractScheduleJobClient implements ScheduleJobClient {

    protected int weight;
    protected boolean available;
    protected ServerAddress webEndpoint;
    protected List<JobDescriptor> jobs = new ArrayList<>();
    protected List<TaskDescriptor> initializedTasks = new ArrayList<>();

    @Override
    public int getWeight() {
        return weight;
    }

    @Override
    public void setWeight(int weight) {
        this.weight = weight;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public ServerAddress getWebEndpoint() {
        return webEndpoint;
    }

    public void setWebEndpoint(ServerAddress webEndpoint) {
        this.webEndpoint = webEndpoint;
    }

    @Override
    public List<JobDescriptor> getJobs() {
        return jobs;
    }

    public void setJobs(List<JobDescriptor> jobs) {
        this.jobs = jobs;
    }

    @Override
    public List<TaskDescriptor> getInitializedTasks() {
        return initializedTasks;
    }

    public void setInitializedTasks(List<TaskDescriptor> initializedTasks) {
        this.initializedTasks = initializedTasks;
    }
}
