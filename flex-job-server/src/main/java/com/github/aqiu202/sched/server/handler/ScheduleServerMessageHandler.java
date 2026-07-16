package com.github.aqiu202.sched.server.handler;

import com.github.aqiu202.flex.core.handler.AnnotationFlexMessageHandler;
import com.github.aqiu202.flex.core.handler.RpcHandler;
import com.github.aqiu202.flex.core.msg.MessageHandlerContext;
import com.github.aqiu202.flex.core.msg.ClientKeepaliveMessage;
import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.flex.util.JacksonUtils;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.server.ScheduleJobServer;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;
import com.github.aqiu202.sched.server.data.RecordType;
import com.github.aqiu202.sched.server.data.TaskRecord;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.manage.ServerTaskManager;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.trans.msg.*;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

public class ScheduleServerMessageHandler extends AnnotationFlexMessageHandler {

    private static final Logger log = LoggerFactory.getLogger(ScheduleServerMessageHandler.class);

    private final ScheduleJobServer server;
    private final ServerTaskManager serverTaskManager;
    private final ClientManager clientManager;

    public ScheduleServerMessageHandler(ScheduleJobServer server) {
        this.server = server;
        this.serverTaskManager = server.getServerTaskManager();
        this.clientManager = this.serverTaskManager.getClientManager();
    }

    @RpcHandler(RegisterOperation.class)
    public synchronized void onRegister(MessageHandlerContext ctx, RegisterOperation regOp) {
        log.debug("客户端正在注册：{}", regOp);
        // 先添加job，赋予job唯一标识，再进行后续注册逻辑
        List<JobDescriptor> jobs = regOp.getJobs();
        if (CollectionUtils.isNotEmpty(jobs)) {
            for (JobDescriptor job : jobs) {
                this.serverTaskManager.addJob(job);
            }
        }
        RegisteredClientDescriptor registeredClient = this.clientManager.registerClient(ctx, regOp);
        ctx.setResultWithTraceId(new RegisterOperationResult(registeredClient));
    }

    @RpcHandler(ConfirmOperation.class)
    public synchronized void onConfirm(ChannelHandlerContext ctx, ConfirmOperation confirmOperation) {
        ClientManager cm = this.clientManager;
        RegisteredClientDescriptor registeredClient = confirmOperation.getRegisteredClient();
        String clientId = cm.getClientId(ctx);
        log.debug("接收到客户端[{}-{}]的确认", registeredClient.getId(), registeredClient.getName());
        cm.confirmClient(clientId);
        ClientDescriptor client = cm.getClientStore().findById(clientId);
        ServerTaskManager gtm = this.serverTaskManager;
        JobManager jm = gtm.getJobManager();
        List<JobDescriptor> jobs = client.getJobs();
        for (JobDescriptor job : jobs) {
            String jobId = job.getId();
            log.debug("正在标记Job[{}]的状态为可用", job);
            jm.activeJob(jobId);
            log.debug("正在将Job[{}]相关的任务状态恢复为可用", job);
            gtm.activeTaskByJobId(jobId);
        }
    }

    @RpcHandler(UnregisterOperation.class)
    public synchronized void onUnRegister(ChannelHandlerContext ctx, UnregisterOperation unregisterOperation) {
        log.debug("客户端[{}]正在注销", unregisterOperation.getClientName());
        this.server.processRemove(ctx);
        List<TriggerOperation> unExecutedTasks = unregisterOperation.getUnExecutedTasks();
        if (CollectionUtils.isNotEmpty(unExecutedTasks)) {
            for (TriggerOperation unExecutedTask : unExecutedTasks) {
                this.serverTaskManager.reScheduleUnExecutedTask(unExecutedTask);
            }
        }
    }

    @RpcHandler(TriggerReplyOperation.class)
    public void onTriggerReply(ChannelHandlerContext ctx, TriggerReplyOperation replyOperation) {
        String taskId = replyOperation.getTaskId();
        TaskRecordStore taskRecordStore = this.serverTaskManager.getTaskRecordStore();
        if (taskRecordStore != null) {
            TaskDescriptor td = this.serverTaskManager.getTaskManager().findById(taskId);
            if (td == null) {
                return;
            }
            String clientId = this.clientManager.getClientId(ctx);
            RegisteredClientDescriptor client = this.clientManager.getClientStore().findById(clientId);
            if (client == null) {
                return;
            }
            TaskRecord tr = new TaskRecord();
            tr.setType(RecordType.TASK_RESULT.getCode());
            tr.setClientName(client.getName());
            tr.setClientId(clientId);
            tr.setClientAddr(client.getAddress());
            tr.setCreatedTime(LocalDateTime.now());
            tr.setTask(td);
            Object result = replyOperation.getResult();
            if (result != null) {
                String str;
                if (result instanceof String) {
                    str = (String) result;
                } else {
                    str = JacksonUtils.toJson(result);
                }
                tr.setResult(str);
            }
            tr.setDescription(replyOperation.getErrMsg());
            taskRecordStore.add(tr);
        }
    }

    @RpcHandler(ClientNotifyOperation.class)
    public void onClientNotify(ClientNotifyOperation notifyOperation) {
        String clientId = notifyOperation.getClientId();
        TaskRecordStore taskRecordStore = this.serverTaskManager.getTaskRecordStore();
        if (taskRecordStore != null) {
            String taskId = notifyOperation.getTaskId();
            TaskDescriptor td = this.serverTaskManager.getTaskManager().findById(taskId);
            if (td == null) {
                return;
            }
            RegisteredClientDescriptor client = this.clientManager.getClientStore().findById(clientId);
            if (client == null) {
                return;
            }
            TaskRecord tr = new TaskRecord();
            tr.setType(RecordType.CLIENT_LOG.getCode());
            tr.setClientName(client.getName());
            tr.setClientId(clientId);
            tr.setClientAddr(client.getAddress());
            tr.setCreatedTime(LocalDateTime.now());
            tr.setTask(td);
            tr.setDescription(notifyOperation.getMessage());
            taskRecordStore.add(tr);
        }
    }

    @RpcHandler(InitializeTasksOperation.class)
    public void onInitializeTasks(InitializeTasksOperation ito) {
        log.debug("接收到客户端的初始化任务： {}", ito.getInitializeTasks());
        List<InitializeTask> initializeTasks = ito.getInitializeTasks();
        if (CollectionUtils.isNotEmpty(initializeTasks)) {
            for (InitializeTask initializeTask : initializeTasks) {
                this.serverTaskManager.createInitializeTask(initializeTask);
            }
        }
    }

    @RpcHandler(value = ClientKeepaliveMessage.class, order = Integer.MIN_VALUE)
    public void onKeepalive(MessageHandlerContext ctx, ClientKeepaliveMessage keepaliveOperation) {
        RegisteredClientDescriptor client = this.clientManager.getRegisteredClient(ctx.getCtx());
        if (client != null) {
            long latency = System.currentTimeMillis() - keepaliveOperation.getTime();
            if (latency < 0) {
                latency = 0;
            }
            client.setLatency(latency);
        }
        RegisteredClientDescriptor registeredClient = this.clientManager.getRegisteredClient(ctx.getCtx());
        log.debug("接收到客户端[{}-{}]的心跳", registeredClient.getName(), registeredClient.getId());
        ctx.markProcessed();
    }


}

