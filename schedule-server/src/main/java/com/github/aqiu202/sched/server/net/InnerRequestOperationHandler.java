package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.server.client.ClientStore;
import com.github.aqiu202.sched.server.client.RegisteredScheduleJobClient;
import com.github.aqiu202.sched.server.data.RecordType;
import com.github.aqiu202.sched.server.data.TaskRecord;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.manage.GroupTaskManager;
import com.github.aqiu202.sched.server.manage.ServerWorker;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;
import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.simple.*;
import com.github.aqiu202.sched.util.CollectionUtils;
import com.github.aqiu202.sched.util.JacksonUtils;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

public class InnerRequestOperationHandler implements RequestOperationHandler {

    private static final Logger log = LoggerFactory.getLogger(InnerRequestOperationHandler.class);
    private final ServerWorker serverWorker;
    private final GroupTaskManager groupTaskManager;
    private final ClientManager clientManager;

    public InnerRequestOperationHandler(ServerWorker serverWorker) {
        this.groupTaskManager = serverWorker.getGroupTaskManager();
        this.clientManager = serverWorker.getClientManager();
        this.serverWorker = serverWorker;
    }

    @RpcHandler(value = Operation.CODE_REGISTER, acceptTypes = RegisterOperation.class)
    public void onRegister(ChannelHandlerContext ctx, RegisterOperation regOp) {
        log.debug("客户端正在注册：{}", regOp);
        // 先添加job，赋予job唯一标识，再进行后续注册逻辑
        List<JobDescriptor> jobs = regOp.getJobs();
        if (CollectionUtils.isNotEmpty(jobs)) {
            for (JobDescriptor job : jobs) {
                this.groupTaskManager.addJob(job);
            }
        }
        this.clientManager.registerClient(ctx, regOp);
    }

    @RpcHandler(value = Operation.CODE_CONFIRM)
    public void onConfirm(ChannelHandlerContext ctx) {
        ClientManager cm = this.clientManager;
        String clientName = cm.getClientName(ctx);
        log.debug("接收到客户端[{}]的确认", clientName);
        cm.confirmClient(clientName);
        ScheduleJobClient client = cm.getClientStore().getClient(clientName);
        GroupTaskManager gtm = this.groupTaskManager;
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

    @RpcHandler(value = Operation.CODE_UNREGISTER, acceptTypes = UnregisterOperation.class)
    public void onUnRegister(ChannelHandlerContext ctx, UnregisterOperation unregisterOperation) {
        log.debug("客户端[{}]正在注销", unregisterOperation.getClientName());
        this.serverWorker.processRemove(ctx);
        List<TriggerOperationResult> unExecutedTasks = unregisterOperation.getUnExecutedTasks();
        if (CollectionUtils.isNotEmpty(unExecutedTasks)) {
            for (TriggerOperationResult unExecutedTask : unExecutedTasks) {
                this.groupTaskManager.reScheduleUnExecutedTask(unExecutedTask);
            }
        }
    }

    @RpcHandler(value = Operation.CODE_TRIGGER_REPLY, acceptTypes = TriggerReplyOperation.class)
    public void onTriggerReply(ChannelHandlerContext ctx, TriggerReplyOperation replyOperation) {
        String taskId = replyOperation.getTaskId();
        TaskRecordStore taskRecordStore = this.groupTaskManager.getTaskRecordStore();
        if (taskRecordStore != null) {
            TaskDescriptor td = this.groupTaskManager.getTaskManager().findById(taskId);
            TaskRecord tr = new TaskRecord();
            tr.setType(RecordType.TASK_RESULT.getCode());
            String clientName = this.clientManager.getClientName(ctx);
            RegisteredScheduleJobClient client = (RegisteredScheduleJobClient) this.clientManager.getClientStore().getClient(clientName);
            tr.setClientName(clientName);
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

    @RpcHandler(value = Operation.CODE_CLIENT_NOTIFY, acceptTypes = ClientNotifyOperation.class)
    public void onClientNotify(ClientNotifyOperation notifyOperation) {
        String clientName = notifyOperation.getClientName();
        TaskRecordStore taskRecordStore = this.groupTaskManager.getTaskRecordStore();
        if (taskRecordStore != null) {
            String taskId = notifyOperation.getTaskId();
            TaskDescriptor td = this.groupTaskManager.getTaskManager().findById(taskId);
            TaskRecord tr = new TaskRecord();
            tr.setType(RecordType.CLIENT_LOG.getCode());
            RegisteredScheduleJobClient client = (RegisteredScheduleJobClient) this.clientManager.getClientStore().getClient(clientName);
            tr.setClientName(clientName);
            tr.setClientAddr(client.getAddress());
            tr.setCreatedTime(LocalDateTime.now());
            tr.setTask(td);
            tr.setDescription(notifyOperation.getMessage());
            taskRecordStore.add(tr);
        }
    }

    @RpcHandler(value = Operation.CODE_INITIALIZE_TASKS, acceptTypes = InitializeTasksOperation.class)
    public void onInitializeTasks(InitializeTasksOperation ito) {
        log.debug("接收到客户端的初始化任务： {}", ito.getInitializeTasks());
        List<InitializeTask> initializeTasks = ito.getInitializeTasks();
        if (CollectionUtils.isNotEmpty(initializeTasks)) {
            for (InitializeTask initializeTask : initializeTasks) {
                this.groupTaskManager.createInitializeTask(initializeTask);
            }
        }
    }

    @RpcHandler(value = Operation.CODE_KEEPALIVE, acceptTypes = KeepaliveOperation.class)
    public void onKeepalive(KeepaliveOperation keepaliveOperation) {
        String clientName = keepaliveOperation.getClientName();
        log.debug("接收到客户端[{}]的心跳", clientName);
        ClientStore clientStore = this.clientManager.getClientStore();
        ScheduleJobClient client = clientStore.getClient(clientName);
        if (client instanceof RegisteredScheduleJobClient) {
            long latency = System.currentTimeMillis() - keepaliveOperation.getTime();
            if (latency < 0) {
                latency = 0;
            }
            ((RegisteredScheduleJobClient) client).setLatency(latency);
        }
    }


}
