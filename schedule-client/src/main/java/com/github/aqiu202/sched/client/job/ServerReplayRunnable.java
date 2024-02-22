package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.sched.trans.msg.MessageHeader;
import com.github.aqiu202.sched.trans.msg.OperationCommand;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import com.github.aqiu202.sched.trans.msg.ResponseMessage;
import com.github.aqiu202.sched.trans.msg.simple.TriggerOperationResult;
import com.github.aqiu202.sched.trans.msg.simple.TriggerReplyOperation;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.Future;
import java.util.function.Supplier;

public class ServerReplayRunnable implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(ServerReplayRunnable.class);

    private final Supplier<Future<?>> futureSupplier;

    private final ChannelHandlerContext ctx;

    private final ResponseMessage responseMessage;

    private final ExecutingTasks executingTasks;

    public ServerReplayRunnable(Supplier<Future<?>> futureSupplier, ChannelHandlerContext ctx,
                                ResponseMessage responseMessage, ExecutingTasks executingTasks) {
        this.futureSupplier = futureSupplier;
        this.ctx = ctx;
        this.responseMessage = responseMessage;
        this.executingTasks = executingTasks;
    }

    @Override
    public void run() {
        TriggerOperationResult tor = (TriggerOperationResult) this.responseMessage.getBody();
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
        RequestMessage replyMessage = new RequestMessage();
        MessageHeader header = this.responseMessage.getHeader();
        header.setCommandCode(OperationCommand.triggerReply.getCommandCode());
        replyMessage.setHeader(header);
        TriggerReplyOperation replyOperation = new TriggerReplyOperation(success, result, tor);
        replyOperation.setActualExecuteTime(ZonedDateTime.now());
        if (throwable != null) {
            replyOperation.setErrType(throwable.getClass().getName());
            replyOperation.setErrMsg(throwable.getMessage());
        }
        replyMessage.setBody(replyOperation);
        this.ctx.writeAndFlush(replyMessage);
        log.debug("执行结果：{}, 执行时间：{}", result, tor.getExecuteTime().withZoneSameInstant(ZoneId.systemDefault()));
    }
}
