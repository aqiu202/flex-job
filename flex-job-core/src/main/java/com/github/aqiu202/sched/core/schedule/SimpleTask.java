package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.trigger.Trigger;

public class SimpleTask<T,J extends Job<T>> implements Task<T,J> {

    protected Trigger trigger;
    protected J job;
    protected TaskParameters parameters;

    public SimpleTask() {
    }

    public SimpleTask(Trigger trigger, J job) {
        this(trigger, job, null);
    }

    public SimpleTask(Trigger trigger, J job, TaskParameters parameters) {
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
    public J getJob() {
        return job;
    }

    public void setJob(J job) {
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
