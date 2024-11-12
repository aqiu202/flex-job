package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.SimpleJob;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.trigger.Trigger;

import java.util.function.Consumer;

public class SimpleVoidTask extends SimpleTask<Object, Job<Object>> {

    public SimpleVoidTask() {
    }

    public SimpleVoidTask(Trigger trigger, Job<Object> job) {
        this.trigger = trigger;
        this.job = job;
    }

    public SimpleVoidTask(Trigger trigger, String jobKeyName, Runnable runnable) {
        this.trigger = trigger;
        this.job = SimpleJob.builder().key(jobKeyName).runnable(runnable).build();
    }

    public SimpleVoidTask(Trigger trigger, String jobKeyName, Consumer<ExecutionContext> consumer) {
        this.trigger = trigger;
        this.job = SimpleJob.builder().key(jobKeyName).consumer(consumer).build();
    }

}
