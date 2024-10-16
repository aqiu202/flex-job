package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.flex.core.msg.FlexMessage;
import com.github.aqiu202.flex.core.msg.MessageHandlerContext;
import com.github.aqiu202.sched.trans.msg.TriggerOperationResult;
import com.github.aqiu202.sched.trans.msg.TriggerReplyOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.Future;
import java.util.function.Supplier;

public class ServerReplayRunnable implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(ServerReplayRunnable.class);

    private final Supplier<Future<?>> futureSupplier;

    private final MessageHandlerContext ctx;

    private final ExecutingTasks executingTasks;

    public ServerReplayRunnable(Supplier<Future<?>> futureSupplier, MessageHandlerContext ctx, ExecutingTasks executingTasks) {
        this.futureSupplier = futureSupplier;
        this.ctx = ctx;
        this.executingTasks = executingTasks;
    }

    @Override
    public void run() {
        FlexMessage responseMessage = this.ctx.getMessage();
        TriggerOperationResult tor = (TriggerOperationResult) responseMessage.getBody().resolvedContent();
        Future<?> future = this.futureSupplier.get();
        boolean success = false;
        Object result = null;
        Throwable throwable = null;
        if (future != null) {
            try {
                result = future.get();
                success = true;
            } catch (Throwable e) {
                throwable = e;
            } finally {
                executingTasks.removeTask(tor);
            }
        }
        TriggerReplyOperation replyOperation = new TriggerReplyOperation(success, result, tor);
        replyOperation.setActualExecuteTime(ZonedDateTime.now());
        if (throwable != null) {
            replyOperation.setErrType(throwable.getClass().getName());
            replyOperation.setErrMsg(throwable.getMessage());
        }
        this.ctx.writeAndFlush(replyOperation.withTraceId(responseMessage.getHeader().getTraceId()));
        log.debug("执行结果：{}, 执行时间：{}", result, tor.getExecuteTime().withZoneSameInstant(ZoneId.systemDefault()));
    }
}
