package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.server.http.SseSessionContext;
import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.simple.ClientNotifyOperation;
import com.github.aqiu202.sched.trans.msg.simple.TriggerReplyOperation;
import com.github.aqiu202.sched.util.DateTimeUtils;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class SseSessionRequestOperationHandler implements RequestOperationHandler {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private final SseSessionContext context;

    public SseSessionRequestOperationHandler(SseSessionContext context) {
        this.context = context;
    }

    @RpcHandler(value = Operation.CODE_TRIGGER_REPLY, acceptTypes = TriggerReplyOperation.class)
    public void onTriggerReply(TriggerReplyOperation replyOperation) {
        if (this.context != null) {
            String taskId = replyOperation.getTaskId();
            ZonedDateTime executeTime = replyOperation.getExecuteTime();
            ZonedDateTime actualExecuteTime = replyOperation.getActualExecuteTime();
            this.context.sendMessage(taskId,
                    String.format("任务[%s]被调度执行了，计划执行时间：[%s]，实际执行时间：[%s]", taskId,
                            executeTime.withZoneSameInstant(ZoneId.systemDefault()).format(TIME_FORMATTER),
                            actualExecuteTime.withZoneSameInstant(ZoneId.systemDefault()).format(TIME_FORMATTER)));
        }
    }

    @RpcHandler(value = Operation.CODE_CLIENT_NOTIFY, acceptTypes = ClientNotifyOperation.class)
    public void onClientNotify(ClientNotifyOperation notifyOperation) {
        if (this.context != null) {
            String clientName = notifyOperation.getClientName();
            String message = notifyOperation.getMessage();
            this.context.sendMessage(notifyOperation.getTaskId(),
                    String.format("%s - 客户端[%s]通知：[%s]", DateTimeUtils.nowString(), clientName, message));
        }
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
