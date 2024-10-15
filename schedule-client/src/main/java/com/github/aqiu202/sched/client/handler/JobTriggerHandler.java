package com.github.aqiu202.sched.client.handler;

import com.github.aqiu202.flex.core.msg.MessageHandlerContext;
import com.github.aqiu202.sched.client.job.ExecutingTasks;
import com.github.aqiu202.sched.client.job.JobFutureSupplier;
import com.github.aqiu202.sched.client.job.ServerReplayRunnable;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.schedule.CallableExecutor;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;
import com.github.aqiu202.sched.trans.msg.TriggerOperationResult;

import java.time.ZonedDateTime;
import java.util.concurrent.Future;
import java.util.function.Supplier;

public interface JobTriggerHandler {

    default void handle(TriggerOperationResult tor, Job<?> job, MessageHandlerContext ctx) {
        ZonedDateTime executeTime = tor.getExecuteTime();
        Supplier<Future<?>> futureSupplier = new JobFutureSupplier(this.buildContext(tor), job, this.getCallableExecutor());
        ExecutingTasks executingTasks = this.getExecutingTasks();
        ServerReplayRunnable serverReplayRunnable = new ServerReplayRunnable(futureSupplier, ctx, executingTasks);
        ZonedDateTime now = ZonedDateTime.now();
        if (executeTime.compareTo(now) <= 0) {
            serverReplayRunnable.run();
        } else {
            executingTasks.addTask(tor);
            this.getOnceScheduler().doSchedule(serverReplayRunnable, executeTime);
        }
    }

    default ExecutionContext buildContext(TriggerOperationResult tor) {
        return tor.toExecutionContext();
    }

    CallableExecutor getCallableExecutor();

    OnceScheduler getOnceScheduler();

    ExecutingTasks getExecutingTasks();
}
