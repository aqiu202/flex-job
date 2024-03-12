package com.github.aqiu202.sched.server.manage;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.server.client.*;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.data.TestTaskRecordStore;
import com.github.aqiu202.sched.server.http.path.PathUtils;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.job.JobStore;
import com.github.aqiu202.sched.server.lb.ClientSelectors;
import com.github.aqiu202.sched.server.net.InnerRequestOperationHandler;
import com.github.aqiu202.sched.server.net.RequestOperationHandler;
import com.github.aqiu202.sched.server.schedule.SimpleServerSchedulerFactory;
import com.github.aqiu202.sched.server.task.TaskManager;
import com.github.aqiu202.sched.server.task.TaskStore;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;
import com.github.aqiu202.sched.trans.handler.MessageProcessor;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import com.github.aqiu202.sched.trans.serialize.MessageSerializerName;
import com.github.aqiu202.sched.util.StringUtils;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ServerWorker implements MessageProcessor<RequestMessage> {

    private static final Logger log = LoggerFactory.getLogger(ServerWorker.class);
    public static final String ROOT_PATH = "/";
    private final ClientManager clientManager;
    private final GroupTaskManager groupTaskManager;
    private final List<RequestOperationHandler> requestHandlers = new ArrayList<>();

    private ServerWorker(ClientManager clientManager, GroupTaskManager groupTaskManager) {
        this.clientManager = clientManager;
        this.groupTaskManager = groupTaskManager;
        this.initRequestHandler();
    }

    private void initRequestHandler() {
        this.addRequestHandler(new InnerRequestOperationHandler(this));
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

    public void addRequestHandler(RequestOperationHandler requestHandler) {
        this.requestHandlers.add(requestHandler);
        this.requestHandlers.sort(Comparator.comparingInt(RequestOperationHandler::getOrder));
    }

    public List<RequestOperationHandler> getRequestHandlers() {
        return Collections.unmodifiableList(this.requestHandlers);
    }

    @Override
    public void processMessage(ChannelHandlerContext ctx, RequestMessage msg) {
        for (RequestOperationHandler requestHandler : this.getRequestHandlers()) {
            requestHandler.process(ctx, msg);
        }
    }

    @Override
    public void processRemove(ChannelHandlerContext ctx) {
        ClientManager clientManager = this.getClientManager();
        if (clientManager.hasClient(ctx)) {
            String clientName = clientManager.getClientName(ctx);
            ScheduleJobClient client = clientManager.getClientStore().getClient(clientName);
            GroupTaskManager gm = this.getGroupTaskManager();
            for (JobDescriptor jobDescriptor : client.getJobs()) {
                gm.subtractJob(jobDescriptor);
            }
            clientManager.removeClient(ctx);
        } else {
            log.debug("客户端未注册或者已经注销：{},不需要再次注销", ctx.channel().remoteAddress());
        }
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
