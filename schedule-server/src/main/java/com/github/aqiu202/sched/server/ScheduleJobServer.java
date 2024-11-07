package com.github.aqiu202.sched.server;

import com.github.aqiu202.flex.core.handler.FlexMessageHandler;
import com.github.aqiu202.flex.server.SimpleFlexServer;
import com.github.aqiu202.flex.server.ioc.BeanWrapper;
import com.github.aqiu202.flex.server.ioc.InjectContext;
import com.github.aqiu202.flex.server.prop.FlexServerConfiguration;
import com.github.aqiu202.flex.server.rest.FlexWebApplication;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.server.config.ScheduleJobServerBuilder;
import com.github.aqiu202.sched.server.config.ScheduleServerConfiguration;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.handler.ScheduleServerMessageHandler;
import com.github.aqiu202.sched.server.handler.SseSessionMessageHandler;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.manage.ServerTaskManager;
import com.github.aqiu202.sched.server.schedule.ServerSchedulerFactory;
import com.github.aqiu202.sched.server.task.TaskManager;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ScheduleJobServer extends SimpleFlexServer {

    private static final Logger log = LoggerFactory.getLogger(ScheduleJobServer.class);

    public static final int DEFAULT_PORT = 9099;

    public static final String DEFAULT_SERVER_LOGGER_NAME = "SCHEDULE-SERVER";

    private final ScheduleServerConfiguration serverConfiguration;

    private final ServerTaskManager serverTaskManager = new ServerTaskManager();
    private InjectContext injectContext;

    public ScheduleJobServer(ScheduleServerConfiguration configuration) {
        super(configuration);
        this.serverConfiguration = configuration;
        ServerSchedulerFactory schedulerFactory = new ServerSchedulerFactory(configuration.getWorkThreads());
        schedulerFactory.setSchedulerThreads(configuration.getSchedulerThreads());
        schedulerFactory.setAdvanceDuration(configuration.getAdvanceDuration());
        this.serverTaskManager.setSchedulerFactory(schedulerFactory);
        this.serverTaskManager.setTaskManager(new TaskManager(configuration.getTaskStore()));
        this.serverTaskManager.setJobManager(new JobManager(configuration.getJobStore()));
        this.serverTaskManager.setTaskRecordStore(configuration.getTaskRecordStore());
        ClientManager clientManager = new ClientManager();
        clientManager.setClientStore(configuration.getClientStore());
        this.serverTaskManager.setClientManager(clientManager);
        this.serverTaskManager.setClientSelector(configuration.getClientSelector());
    }

    public ServerTaskManager getServerTaskManager() {
        return serverTaskManager;
    }

    @Override
    protected FlexWebApplication buildWebApplication() {
        List<String> scanPackages = serverConfiguration.getScanPackages();
        String[] packages;
        if (scanPackages == null) {
            packages = new String[0];
        } else {
            packages = scanPackages.toArray(new String[0]);
        }
        return new FlexWebApplication(this.buildInjectContext(), packages);
    }

    protected InjectContext buildInjectContext() {
        if (this.injectContext != null) {
            return this.injectContext;
        }
        InjectContext context = super.buildInjectContext();
        context.registerSingle(this.serverTaskManager);
        TaskRecordStore taskRecordStore = this.serverTaskManager.getTaskRecordStore();
        if (taskRecordStore != null) {
            context.registerSingle(taskRecordStore);
        }
        ClientManager clientManager = this.serverTaskManager.getClientManager();
        context.registerSingle(clientManager);
        context.registerSingle(clientManager.getClientStore());
        context.registerSingle(clientManager.getClientJobStore());
        JobManager jobManager = this.serverTaskManager.getJobManager();
        context.registerSingle(jobManager);
        context.registerSingle(jobManager.getJobStore());
        TaskManager taskManager = this.serverTaskManager.getTaskManager();
        context.registerSingle(taskManager);
        context.registerSingle(taskManager.getTaskStore());
        this.injectContext = context;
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
        InjectContext context = this.buildInjectContext();
        BeanWrapper<ScheduleServerMessageHandler> serverMessageHandler = context.initialize(ScheduleServerMessageHandler.class);
        BeanWrapper<SseSessionMessageHandler> sseMessageHandler = context.initialize(SseSessionMessageHandler.class);
        List<FlexMessageHandler> messages = Arrays.asList(serverMessageHandler.getBean(), sseMessageHandler.getBean());
        this.addMessageHandler(messages);
    }

    @Override
    public void processRemove(ChannelHandlerContext ctx) {
        ClientManager clientManager = this.serverTaskManager.getClientManager();
        if (clientManager.hasClient(ctx)) {
            String clientId = clientManager.getClientId(ctx);
            RegisteredClientDescriptor client = clientManager.getClientStore().findById(clientId);
            for (JobDescriptor jobDescriptor : client.getJobs()) {
                this.serverTaskManager.subtractJob(jobDescriptor);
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
        this.serverTaskManager.inactiveAllTasks();
        this.serverTaskManager.inactiveAllJobs();
        super.shutdown();
    }


    public static ScheduleJobServerBuilder builder() {
        return new ScheduleJobServerBuilder();
    }

}
