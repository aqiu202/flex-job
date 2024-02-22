package com.github.aqiu202.sched.client.handler;

import com.github.aqiu202.sched.client.job.ExecutingTasks;
import com.github.aqiu202.sched.client.job.JobFutureSupplier;
import com.github.aqiu202.sched.client.job.ServerReplayRunnable;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.schedule.CallableExecutor;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;
import com.github.aqiu202.sched.trans.msg.ResponseMessage;
import com.github.aqiu202.sched.trans.msg.simple.TriggerOperationResult;
import io.netty.channel.ChannelHandlerContext;

import java.time.ZonedDateTime;
import java.util.concurrent.Future;
import java.util.function.Supplier;

public interface JobTriggerHandler {

    default void handle(TriggerOperationResult tor, Job<?> job, ChannelHandlerContext ctx,
                        ResponseMessage responseMessage, ExecutingTasks executingTasks) {
        ZonedDateTime executeTime = tor.getExecuteTime();
        Supplier<Future<?>> futureSupplier = new JobFutureSupplier(this.buildContext(tor), job, this.getCallableExecutor());
        ServerReplayRunnable serverReplayRunnable = new ServerReplayRunnable(futureSupplier, ctx, responseMessage, executingTasks);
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
}
