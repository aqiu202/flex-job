package com.github.aqiu202.sched.server;

import com.github.aqiu202.flex.core.prop.FlexServerConfiguration;
import com.github.aqiu202.flex.server.SimpleFlexServer;
import com.github.aqiu202.flex.server.admin.NettyWebApplication;
import com.github.aqiu202.flex.server.ioc.InjectContext;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.server.config.ScheduleServerConfiguration;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.handler.ServerMessageHandler;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.manage.GroupTaskManager;
import com.github.aqiu202.sched.server.manage.ServerWorker;
import com.github.aqiu202.sched.server.task.TaskManager;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import java.util.List;

public class ScheduleJobServer extends SimpleFlexServer {

    private static final Logger log = LoggerFactory.getLogger(ScheduleJobServer.class);

    public static final String DEFAULT_SERVER_LOGGER_NAME = "SCHEDULE-SERVER";

    private final ScheduleServerConfiguration serverConfiguration;

    public ScheduleJobServer(ScheduleServerConfiguration configuration) {
        super(configuration);
        this.serverConfiguration = configuration;
    }

    protected ServerWorker serverWorker;

    public void setServerWorker(ServerWorker serverWorker) {
        if (this.isStarted()) {
            throw new RuntimeException("已经启动的服务无法更新ServerWorker");
        }
        this.serverWorker = serverWorker;
    }

    @Nonnull
    public ServerWorker getServerWorker() {
        return serverWorker;
    }

    protected NettyWebApplication buildNettyWebApplication() {
        List<String> scanPackages = serverConfiguration.getScanPackages();
        String[] packages;
        if (scanPackages == null) {
            packages = new String[0];
        } else {
            packages = scanPackages.toArray(new String[0]);
        }
        return new NettyWebApplication(this.buildInjectContext(), packages);
    }

    protected InjectContext buildInjectContext() {
        InjectContext context = super.buildInjectContext();
        context.registerSingle(serverWorker);
        GroupTaskManager groupTaskManager = serverWorker.getGroupTaskManager();
        TaskRecordStore taskRecordStore = groupTaskManager.getTaskRecordStore();
        if (taskRecordStore != null) {
            context.registerSingle(taskRecordStore);
        }
        ClientManager clientManager = serverWorker.getClientManager();
        context.registerSingle(clientManager);
        context.registerSingle(clientManager.getClientStore());
        context.registerSingle(groupTaskManager);
        JobManager jobManager = groupTaskManager.getJobManager();
        context.registerSingle(jobManager);
        context.registerSingle(jobManager.getJobStore());
        TaskManager taskManager = groupTaskManager.getTaskManager();
        context.registerSingle(taskManager);
        context.registerSingle(taskManager.getTaskStore());
        return context;
    }

    @Override
    public void onBeforeStart() {
        log.info("调度服务端正在启动...");
    }

    @Override
    public void onStarted() {
        FlexServerConfiguration configuration = this.getConfiguration();
        log.info("调度服务端启动成功，占用端口 {}：(tcp and http with context-path [{}]) ", configuration.getPort(), configuration.getContextPath());
    }

    @Override
    public void initializeAfterStarted() {
        this.addMessageHandler(new ServerMessageHandler(this));
    }

    @Override
    public void processRemove(ChannelHandlerContext ctx) {
        ServerWorker worker = this.getServerWorker();
        ClientManager clientManager = worker.getClientManager();
        if (clientManager.hasClient(ctx)) {
            String clientName = clientManager.getClientName(ctx);
            ClientDescriptor client = clientManager.getClientStore().getClient(clientName);
            GroupTaskManager gm = worker.getGroupTaskManager();
            for (JobDescriptor jobDescriptor : client.getJobs()) {
                gm.subtractJob(jobDescriptor);
            }
            clientManager.removeClient(ctx);
        } else {
            log.debug("客户端未注册或者已经注销：{},不需要再次注销", ctx.channel().remoteAddress());
        }
        super.processRemove(ctx);
    }

    @Override
    public void shutdown() {
        log.warn("ScheduleJob服务端正在停止...");
        GroupTaskManager gtm = this.serverWorker.getGroupTaskManager();
        gtm.inactiveAllTasks();
        gtm.inactiveAllJobs();
        super.shutdown();
    }

}
