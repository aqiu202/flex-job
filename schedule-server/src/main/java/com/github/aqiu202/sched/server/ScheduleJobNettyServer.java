package com.github.aqiu202.sched.server;

import com.github.aqiu202.flex.core.prop.FlexServerConfiguration;
import com.github.aqiu202.flex.server.SimpleFlexRegistry;
import com.github.aqiu202.flex.server.adapter.HttpProtocolAdapter;
import com.github.aqiu202.flex.server.adapter.ProtocolAdapter;
import com.github.aqiu202.flex.server.admin.NettyWebApplication;
import com.github.aqiu202.flex.server.handler.HttpServerProcessHandler;
import com.github.aqiu202.flex.server.http.SseSessionContext;
import com.github.aqiu202.flex.server.ioc.InjectContext;
import com.github.aqiu202.flex.server.ioc.SimpleInjectContext;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.handler.ScheduleJobMessageHandler;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.manage.GroupTaskManager;
import com.github.aqiu202.sched.server.manage.ServerWorker;
import com.github.aqiu202.sched.server.task.TaskManager;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;

public class ScheduleJobNettyServer extends SimpleFlexRegistry {

    private static final Logger log = LoggerFactory.getLogger(ScheduleJobNettyServer.class);

    public static final String DEFAULT_SERVER_LOGGER_NAME = "SCHEDULE-SERVER";

    private LogLevel loggerLevel = LogLevel.DEBUG;

    private String loggerName = DEFAULT_SERVER_LOGGER_NAME;

    public ScheduleJobNettyServer(FlexServerConfiguration configuration) {
        super(configuration);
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


    protected HttpServerProcessHandler buildHttpServerProcessHandler(ServerWorker serverWorker) {
        return new HttpServerProcessHandler(serverWorker.getContextPath(), this.buildNettyWebApplication(serverWorker), this.findSseSessionContext());
    }


    protected NettyWebApplication buildNettyWebApplication(ServerWorker serverWorker) {
        return new NettyWebApplication(this.buildInjectContext(serverWorker));
    }

    protected InjectContext buildInjectContext(ServerWorker serverWorker) {
        InjectContext context = new SimpleInjectContext();
        context.registerSingle(context);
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
        SseSessionContext ssc = this.findSseSessionContext();
        context.registerSingle(ssc);
        return context;
    }

    protected ProtocolAdapter buildHttpProtocolAdapter(ServerWorker serverWorker) {
        return new HttpProtocolAdapter(this.buildHttpServerProcessHandler(serverWorker));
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
        this.addMessageHandler(new ScheduleJobMessageHandler(this.getServerWorker()));
    }

    protected LoggingHandler createLoggerHandler() {
        return new LoggingHandler(this.getLoggerName(), this.getLoggerLevel());
    }

    @Override
    public void shutdown() {
        log.warn("ScheduleJob服务端正在停止...");
        GroupTaskManager gtm = this.serverWorker.getGroupTaskManager();
        gtm.inactiveAllTasks();
        gtm.inactiveAllJobs();
        super.shutdown();
    }

    public LogLevel getLoggerLevel() {
        return this.loggerLevel;
    }

    public String getLoggerName() {
        return this.loggerName;
    }

    public void setLoggerLevel(LogLevel loggerLevel) {
        this.loggerLevel = loggerLevel;
    }

    public void setLoggerName(String loggerName) {
        this.loggerName = loggerName;
    }
}
