package com.github.aqiu202.sched.trans.client;

import com.github.aqiu202.flex.core.client.WeightedObject;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;

import java.util.ArrayList;
import java.util.List;

public class ClientDescriptor implements WeightedObject {

    protected String name;
    protected int weight;
    protected boolean available;
    protected List<JobDescriptor> jobs = new ArrayList<>();
    protected List<TaskDescriptor> initializedTasks = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public List<JobDescriptor> getJobs() {
        return jobs;
    }

    public void setJobs(List<JobDescriptor> jobs) {
        this.jobs = jobs;
    }

    public List<TaskDescriptor> getInitializedTasks() {
        return initializedTasks;
    }

    public void setInitializedTasks(List<TaskDescriptor> initializedTasks) {
        this.initializedTasks = initializedTasks;
    }
}
