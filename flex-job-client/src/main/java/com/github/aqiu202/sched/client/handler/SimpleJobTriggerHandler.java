package com.github.aqiu202.sched.client.handler;

import com.github.aqiu202.sched.client.job.ExecutingTasks;
import com.github.aqiu202.sched.core.schedule.CallableExecutor;
import com.github.aqiu202.sched.core.schedule.ExecutorOnceScheduler;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SimpleJobTriggerHandler implements JobTriggerHandler {

    public SimpleJobTriggerHandler() {
        this(ScheduleTaskFactory.DEFAULT_WORKER_POOL_SIZE, 2);
    }

    public SimpleJobTriggerHandler(ExecutorService executor, OnceScheduler onceScheduler) {
        this.executor = executor;
        this.onceScheduler = onceScheduler;
    }

    public SimpleJobTriggerHandler(int workerThreads, int schedulerThreads) {
        this.executor = Executors.newFixedThreadPool(workerThreads);
        this.onceScheduler = new ExecutorOnceScheduler(schedulerThreads);
    }

    private final ExecutorService executor;
    private final OnceScheduler onceScheduler;

    private final ExecutingTasks executingTasks = new ExecutingTasks();

    @Override
    public CallableExecutor getCallableExecutor() {
        return this.executor::submit;
    }

    @Override
    public OnceScheduler getOnceScheduler() {
        return this.onceScheduler;
    }

    @Override
    public ExecutingTasks getExecutingTasks() {
        return executingTasks;
    }
}
