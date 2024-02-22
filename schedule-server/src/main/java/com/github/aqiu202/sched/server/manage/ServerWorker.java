package com.github.aqiu202.sched.server.manage;

import com.github.aqiu202.sched.server.client.*;
import com.github.aqiu202.sched.server.http.SseSessionContext;
import com.github.aqiu202.sched.server.http.path.PathUtils;
import com.github.aqiu202.sched.server.schedule.SimpleServerSchedulerFactory;
import com.github.aqiu202.sched.server.task.TaskManager;
import com.github.aqiu202.sched.server.task.TaskStore;
import com.github.aqiu202.sched.core.client.ScheduleJobClient;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.util.CollectionUtils;
import com.github.aqiu202.sched.core.util.DateTimeUtils;
import com.github.aqiu202.sched.core.util.JacksonUtils;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.trans.msg.simple.*;
import com.github.aqiu202.sched.server.client.*;
import com.github.aqiu202.sched.server.data.RecordType;
import com.github.aqiu202.sched.server.data.TaskRecord;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.data.TestTaskRecordStore;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.job.JobStore;
import com.github.aqiu202.sched.server.lb.ClientSelectors;
import com.github.aqiu202.sched.trans.handler.MessageProcessor;
import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.OperationCommand;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import com.github.aqiu202.sched.trans.msg.simple.*;
import com.github.aqiu202.sched.trans.serialize.MessageSerializerName;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ServerWorker implements MessageProcessor<RequestMessage> {

    private static final Logger log = LoggerFactory.getLogger(ServerWorker.class);

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    public static final String ROOT_PATH = "/";
    private final ClientManager clientManager;
    private final GroupTaskManager groupTaskManager;

    private SseSessionContext sessionContext;

    private ServerWorker(ClientManager clientManager, GroupTaskManager groupTaskManager) {
        this.clientManager = clientManager;
        this.groupTaskManager = groupTaskManager;
    }

    private String contextPath = ROOT_PATH;

    public GroupTaskManager getGroupTaskManager() {
        return this.groupTaskManager;
    }

    public ClientManager getClientManager() {
        return clientManager;
    }

    public String getContextPath() {
        return contextPath;
    }

    private void setContextPath(String contextPath) {
        this.contextPath = contextPath;
    }

    public SseSessionContext getSessionContext() {
        return sessionContext;
    }

    public void setSessionContext(SseSessionContext sessionContext) {
        this.sessionContext = sessionContext;
    }

    @Override
    public void processMessage(ChannelHandlerContext ctx, RequestMessage msg) {
        int commandCode = msg.getHeader().getCommandCode();
        Operation body = msg.getBody();
        OperationCommand operationCommand = OperationCommand.fromCommandCode(commandCode);
        switch (operationCommand) {
            case register:
                // 处理注册逻辑
                if (body instanceof RegisterOperation) {
                    this.onClientRegister(ctx, (RegisterOperation) body);
                }
                break;
            case confirm:
                // 确认Job可用
                if (body instanceof ConfirmOperation) {
                    this.onClientConfirm(ctx, ((ConfirmOperation) body));
                }
                break;
            case unregister:
                // 处理注销逻辑
                if (body instanceof UnregisterOperation) {
                    UnregisterOperation unregisterOperation = (UnregisterOperation) body;
                    log.debug("客户端[{}]正在注销", unregisterOperation.getClientName());
                    this.processRemove(ctx);
                    List<TriggerOperationResult> unExecutedTasks = unregisterOperation.getUnExecutedTasks();
                    if (CollectionUtils.isNotEmpty(unExecutedTasks)) {
                        for (TriggerOperationResult unExecutedTask : unExecutedTasks) {
                            this.groupTaskManager.reScheduleUnExecutedTask(unExecutedTask);
                        }
                    }
                }
                break;
            case triggerReply:
                // Reply报文
                if (body instanceof TriggerReplyOperation) {
                    TriggerReplyOperation replyOperation = (TriggerReplyOperation) body;
                    String taskId = replyOperation.getTaskId();
                    ZonedDateTime executeTime = replyOperation.getExecuteTime();
                    ZonedDateTime actualExecuteTime = replyOperation.getActualExecuteTime();
                    TaskRecordStore taskRecordStore = this.groupTaskManager.getTaskRecordStore();
                    if (taskRecordStore != null) {
                        TaskDescriptor td = this.groupTaskManager.getTaskManager().findById(taskId);
                        TaskRecord tr = new TaskRecord();
                        tr.setType(RecordType.TASK_RESULT.getCode());
                        String clientName = this.getClientManager().getClientName(ctx);
                        RegisteredScheduleJobClient client = (RegisteredScheduleJobClient) this.getClientManager().getClientStore().getClient(clientName);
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
                    if (this.sessionContext != null) {
                        this.sessionContext.sendMessage(taskId,
                                String.format("任务[%s]被调度执行了，计划执行时间：[%s]，实际执行时间：[%s]", taskId,
                                        executeTime.withZoneSameInstant(ZoneId.systemDefault()).format(TIME_FORMATTER),
                                        actualExecuteTime.withZoneSameInstant(ZoneId.systemDefault()).format(TIME_FORMATTER)));
                    }
                }
                break;
            case clientNotify:
                // 客户端Notify报文
                if (body instanceof ClientNotifyOperation) {
                    ClientNotifyOperation notifyOperation = (ClientNotifyOperation) body;
                    String clientName = notifyOperation.getClientName();
                    String message = notifyOperation.getMessage();
                    TaskRecordStore taskRecordStore = this.groupTaskManager.getTaskRecordStore();
                    if (taskRecordStore != null) {
                        String taskId = notifyOperation.getTaskId();
                        TaskDescriptor td = this.groupTaskManager.getTaskManager().findById(taskId);
                        TaskRecord tr = new TaskRecord();
                        tr.setType(RecordType.CLIENT_LOG.getCode());
                        RegisteredScheduleJobClient client = (RegisteredScheduleJobClient) this.getClientManager().getClientStore().getClient(clientName);
                        tr.setClientName(clientName);
                        tr.setClientAddr(client.getAddress());
                        tr.setCreatedTime(LocalDateTime.now());
                        tr.setTask(td);
                        tr.setDescription(notifyOperation.getMessage());
                        taskRecordStore.add(tr);
                    }
                    if (this.sessionContext != null) {
                        this.sessionContext.sendMessage(notifyOperation.getTaskId(),
                                String.format("%s - 客户端[%s]通知：[%s]", DateTimeUtils.nowString(), clientName, message));
                    }
                }
                break;
            case initializeTasks:
                // 客户端初始化注册任务
                if (body instanceof InitializeTasksOperation) {
                    InitializeTasksOperation ito = (InitializeTasksOperation) body;
                    log.debug("接收到客户端的初始化任务： {}", ito.getInitializeTasks());
                    List<InitializeTask> initializeTasks = ito.getInitializeTasks();
                    if (CollectionUtils.isNotEmpty(initializeTasks)) {
                        GroupTaskManager gm = this.getGroupTaskManager();
                        for (InitializeTask initializeTask : initializeTasks) {
                            gm.createInitializeTask(initializeTask);
                        }
                    }
                }
                break;
            case keepalive:
                // 心跳报文
                if (body instanceof KeepaliveOperation) {
                    KeepaliveOperation keepaliveOperation = (KeepaliveOperation) body;
                    String clientName = keepaliveOperation.getClientName();
                    log.debug("接收到客户端[{}]的心跳", clientName);
                    ClientStore clientStore = this.getClientManager().getClientStore();
                    ScheduleJobClient client = clientStore.getClient(clientName);
                    if (client instanceof RegisteredScheduleJobClient) {
                        long latency = System.currentTimeMillis() - keepaliveOperation.getTime();
                        if (latency < 0) {
                            latency = 0;
                        }
                        ((RegisteredScheduleJobClient) client).setLatency(latency);
                    }
                }
                break;
        }
    }

    private synchronized void onClientConfirm(ChannelHandlerContext ctx, ConfirmOperation body) {
        ClientManager cm = this.getClientManager();
        String clientName = cm.getClientName(ctx);
        log.debug("接收到客户端[{}]的确认", clientName);
        cm.confirmClient(clientName);
        ScheduleJobClient client = cm.getClientStore().getClient(clientName);
        GroupTaskManager gtm = this.getGroupTaskManager();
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

    private void onClientRegister(ChannelHandlerContext ctx, ScheduleJobClient client) {
        log.debug("客户端正在注册：{}", client);
        // 先添加job，赋予job唯一标识，再进行后续注册逻辑
        List<JobDescriptor> jobs = client.getJobs();
        if (CollectionUtils.isNotEmpty(jobs)) {
            for (JobDescriptor job : jobs) {
                this.onJobAdded(job);
            }
        }
        this.getClientManager().registerClient(ctx, client);
    }

    @Override
    public void processRemove(ChannelHandlerContext ctx) {
        ClientManager clientManager = this.getClientManager();
        if (clientManager.hasClient(ctx)) {
            String clientName = clientManager.getClientName(ctx);
            ScheduleJobClient client = clientManager.getClientStore().getClient(clientName);
            for (JobDescriptor jobDescriptor : client.getJobs()) {
                this.onJobSubtract(jobDescriptor);
            }
            clientManager.removeClient(ctx);
        } else {
            log.debug("客户端未注册或者已经注销：{},不需要再次注销", ctx.channel().remoteAddress());
        }
    }

    protected void onJobAdded(JobDescriptor job) {
        this.getGroupTaskManager().addJob(job);
    }

    protected void onJobSubtract(JobDescriptor jobDescriptor) {
        this.getGroupTaskManager().subtractJob(jobDescriptor);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private ClientManager clientManager = new ClientManager();
        private ClientSelector clientSelector = ClientSelectors.POLLING;
        private SimpleServerSchedulerFactory schedulerFactory = new SimpleServerSchedulerFactory();
        private Integer schedulerThreads;
        private Integer workThreads;
        private Duration advanceDuration = Duration.ZERO;
        private MessageSerializerName messageSerializerName = MessageSerializerName.JSON;
        private JobManager jobManager;
        private TaskManager taskManager;
        private JobStore jobStore;
        private TaskStore taskStore;
        private TaskRecordStore taskRecordStore = new TestTaskRecordStore();
        private GroupTaskManager groupTaskManager;
        private ClientStore clientStore;
        private String contextPath = ROOT_PATH;

        public Builder clientManager(ClientManager clientManager) {
            if (clientManager != null) {
                this.clientManager = clientManager;
            }
            return this;
        }

        public Builder clientSelector(ClientSelector clientSelector) {
            if (clientSelector != null) {
                this.clientSelector = clientSelector;
            }
            return this;
        }

        public Builder workThreads(int workThreads) {
            this.workThreads = workThreads;
            return this;
        }

        public Builder schedulerThreads(int schedulerThreads) {
            this.schedulerThreads = schedulerThreads;
            return this;
        }

        public Builder advanceDuration(Duration advanceDuration) {
            if (advanceDuration != null) {
                this.advanceDuration = advanceDuration;
            }
            return this;
        }

        public Builder taskRecordStore(TaskRecordStore taskRecordStore) {
            if (taskRecordStore != null) {
                this.taskRecordStore = taskRecordStore;
            }
            return this;
        }

        public Builder groupTaskManager(GroupTaskManager groupTaskManager) {
            this.groupTaskManager = groupTaskManager;
            return this;
        }

        public Builder jobManager(JobManager jobManager) {
            this.jobManager = jobManager;
            return this;
        }

        public Builder taskManager(TaskManager taskManager) {
            this.taskManager = taskManager;
            return this;
        }

        public Builder jobStore(JobStore jobStore) {
            this.jobStore = jobStore;
            return this;
        }

        public Builder taskStore(TaskStore taskStore) {
            this.taskStore = taskStore;
            return this;
        }

        public Builder clientStore(ClientStore clientStore) {
            this.clientStore = clientStore;
            return this;
        }

        public Builder messageSerializerName(MessageSerializerName messageSerializerName) {
            if (messageSerializerName != null) {
                this.messageSerializerName = messageSerializerName;
            }
            return this;
        }

        public Builder contextPath(String contextPath) {
            if (StringUtils.isNotBlank(contextPath)) {
                this.contextPath = PathUtils.handlerPath(contextPath);
            }
            return this;
        }

        public ServerWorker build() {
            if (this.clientStore != null) {
                this.clientManager.setClientStore(this.clientStore);
            }
            if (this.groupTaskManager == null) {
                this.groupTaskManager = new GroupTaskManager();
            }
            if (this.workThreads != null) {
                this.schedulerFactory = new SimpleServerSchedulerFactory(this.workThreads);
            }
            if (this.schedulerThreads != null) {
                this.schedulerFactory.setSchedulerThreads(this.schedulerThreads);
            }
            this.schedulerFactory.setAdvanceDuration(this.advanceDuration);
            this.groupTaskManager.setSchedulerFactory(this.schedulerFactory);
            ClientChannelSelector clientChannelSelector = new SimpleClientChannelSelector(this.clientManager,
                    this.clientSelector);
            this.groupTaskManager.setClientChannelSelector(clientChannelSelector);
            this.groupTaskManager.setMessageSerializerName(this.messageSerializerName);
            if (this.jobManager != null) {
                this.groupTaskManager.setJobManager(this.jobManager);
            }
            if (this.taskManager != null) {
                this.groupTaskManager.setTaskManager(this.taskManager);
            }
            if (this.jobStore != null) {
                this.groupTaskManager.getJobManager().setJobStore(jobStore);
            }
            if (this.taskStore != null) {
                this.groupTaskManager.getTaskManager().setTaskStore(taskStore);
            }
            if (this.taskRecordStore != null) {
                this.groupTaskManager.setTaskRecordStore(taskRecordStore);
            }
            ServerWorker result = new ServerWorker(this.clientManager, this.groupTaskManager);
            result.setContextPath(this.contextPath);
            return result;
        }

    }

}
