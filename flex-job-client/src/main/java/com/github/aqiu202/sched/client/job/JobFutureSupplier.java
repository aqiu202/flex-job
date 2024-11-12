package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.sched.core.job.InputCallable;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.schedule.CallableExecutor;

import java.util.concurrent.Future;
import java.util.function.Supplier;

public class JobFutureSupplier implements Supplier<Future<?>> {

    private final ExecutionContext executionContext;
    private final Job<?> job;
    private final CallableExecutor callableExecutor;

    public JobFutureSupplier(ExecutionContext executionContext, Job<?> job, CallableExecutor callableExecutor) {
        this.executionContext = executionContext;
        this.job = job;
        this.callableExecutor = callableExecutor;
    }

    @Override
    public Future<?> get() {
        return this.callableExecutor.execute(new InputCallable<>(this.executionContext, job.getResolvedFunction()));
    }
}
