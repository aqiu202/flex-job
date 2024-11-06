package com.github.aqiu202.sched.server.handler;

import com.github.aqiu202.flex.core.handler.AnnotationFlexMessageHandler;
import com.github.aqiu202.flex.core.handler.RpcHandler;
import com.github.aqiu202.flex.core.msg.MessageHandlerContext;
import com.github.aqiu202.flex.server.http.SseSessionContext;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.trans.msg.ClientNotifyOperation;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;
import com.github.aqiu202.sched.trans.msg.TriggerReplyOperation;
import com.github.aqiu202.sched.server.util.DateTimeUtils;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class SseSessionMessageHandler extends AnnotationFlexMessageHandler {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final SseSessionContext context;
    private final ClientManager clientManager;

    public SseSessionMessageHandler(SseSessionContext context, ClientManager clientManager) {
        this.context = context;
        this.clientManager = clientManager;
    }

    @RpcHandler(value = ClientNotifyOperation.class)
    public void onClientNotify(ClientNotifyOperation notifyOperation) {
        if (this.context != null) {
            String clientName = notifyOperation.getClientId();
            String message = notifyOperation.getMessage();
            this.context.sendMessage(notifyOperation.getTaskId(),
                    String.format("%s - 客户端[%s]通知：[%s]", DateTimeUtils.nowString(), clientName, message));
        }
    }

    @RpcHandler(TriggerReplyOperation.class)
    public void onTriggerReply(MessageHandlerContext ctx, TriggerReplyOperation msg) {
        if (this.context != null) {
            String taskId = msg.getTaskId();
            ZonedDateTime executeTime = msg.getExecuteTime();
            ZonedDateTime actualExecuteTime = msg.getActualExecuteTime();
            RegisteredClientDescriptor registeredClient = this.clientManager.getRegisteredClient(ctx.getCtx());
            this.context.sendMessage(taskId,
                    String.format("任务[%s]被客户端[%s-%s]调度执行了，计划执行时间：[%s]，实际执行时间：[%s]", taskId,
                            registeredClient.getName(),
                            registeredClient.getId(),
                            executeTime.withZoneSameInstant(ZoneId.systemDefault()).format(TIME_FORMATTER),
                            actualExecuteTime.withZoneSameInstant(ZoneId.systemDefault()).format(TIME_FORMATTER)));
        }
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
