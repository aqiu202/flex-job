package com.github.aqiu202.sched.core.schedule;


import com.github.aqiu202.sched.core.clock.ClockWrapper;
import com.github.aqiu202.sched.core.job.InputCallable;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.task.DefaultCallableExecutor;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.runtime.TaskParameters;

import java.time.ZonedDateTime;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

public interface ScheduleTask<T,J extends Job<T>> extends Task<T,J>, ClockWrapper {

    String getId();

    OnceScheduler getOnceScheduler();

    void setOnceScheduler(OnceScheduler onceScheduler);

    void resetTrigger(Trigger trigger);

    void setParameters(TaskParameters parameters);

    void start();

    default CallableExecutor getCallableExecutor() {
        return DefaultCallableExecutor.INSTANCE;
    }

    default Future<T> runOnce(ExecutionContext param) {
        return this.getCallableExecutor().execute(this.buildJobCallable(param));
    }

    default Callable<T> buildJobCallable(ExecutionContext param) {
        return new InputCallable<>(param, this.getJob().getResolvedFunction());
    }

    void pause();

    void resume();

    void invalid();

    default void cancel() {
        this.cancel(false);
    }

    void cancel(boolean force);

    void restart();

    boolean isCanceled();

    boolean isPaused();

    boolean isExecuteImmediately();

    boolean isValid();

    default ExecutionContext buildContext() {
        return this.buildContext(ZonedDateTime.now());
    }

    default ExecutionContext buildContext(TaskParameters params) {
        return this.buildContext(params, ZonedDateTime.now());
    }

    default ExecutionContext buildContext(ZonedDateTime executionTime) {
        return this.buildContext(new TaskParameters(), executionTime);
    }

    ExecutionContext buildContext(TaskParameters params, ZonedDateTime executionTime);

}
