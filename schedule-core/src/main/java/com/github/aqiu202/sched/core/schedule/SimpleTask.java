package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.trigger.Trigger;

public class SimpleTask<T> implements Task<T> {

    protected Trigger trigger;
    protected Job<T> job;
    protected TaskParameters parameters;

    public SimpleTask() {
    }

    public SimpleTask(Trigger trigger, Job<T> job) {
        this(trigger, job, null);
    }

    public SimpleTask(Trigger trigger, Job<T> job, TaskParameters parameters) {
        this.trigger = trigger;
        this.job = job;
        this.parameters = parameters;
    }

    @Override
    public Trigger getTrigger() {
        return trigger;
    }

    public void setTrigger(Trigger trigger) {
        this.trigger = trigger;
    }

    @Override
    public Job<T> getJob() {
        return job;
    }

    public void setJob(Job<T> job) {
        this.job = job;
    }

    @Override
    public TaskParameters getParameters() {
        return parameters;
    }

    public void setParameters(TaskParameters parameters) {
        this.parameters = parameters;
    }
}
