package com.github.aqiu202.sched.server.config;

import com.github.aqiu202.sched.server.ScheduleJobServer;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.manage.GroupTaskManager;
import com.github.aqiu202.sched.server.manage.ServerWorker;
import com.github.aqiu202.sched.server.schedule.SimpleServerSchedulerFactory;
import com.github.aqiu202.sched.server.task.TaskStore;
import com.github.aqiu202.sched.server.job.JobStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@EnableConfigurationProperties(ScheduleServerProperty.class)
public class ScheduleServerAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(ServerWorker.class)
    public ServerWorker serverWorker(
            ScheduleServerProperty serverProperty,
            GroupTaskManager groupTaskManager,
            @Autowired(required = false) JobStore jobStore,
            @Autowired(required = false) TaskStore taskStore,
            @Autowired(required = false) TaskRecordStore taskRecordStore) {
        return ServerWorker.builder()
                .groupTaskManager(groupTaskManager)
                .messageSerializerName(serverProperty.getSerializerName())
                .workThreads(serverProperty.getWorkThreads())
                .schedulerThreads(serverProperty.getScheduleThreads())
                .jobStore(jobStore)
                .taskStore(taskStore)
                .taskRecordStore(taskRecordStore)
                .advanceDuration(serverProperty.getAdvanceDuration())
                .clientSelector(serverProperty.getLoadBalanceStrategy().getClientSelector())
                .build();
    }

    @Bean
    public ClientManager clientManager(ServerWorker serverWorker) {
        return serverWorker.getClientManager();
    }

    @Bean
    @ConditionalOnMissingBean
    public GroupTaskManager groupTaskManager() {
        return new GroupTaskManager();
    }

    @Bean
    public SimpleServerSchedulerFactory serverSchedulerFactory(GroupTaskManager groupTaskManager) {
        return groupTaskManager.getSchedulerFactory();
    }

    @Bean
    public ScheduleJobServer scheduleJobNettyServer(ScheduleServerProperty serverProperty,
                                                    ServerWorker serverWorker) {
        ScheduleJobServer server = new ScheduleJobServer(serverProperty.getPort());
        server.setServerWorker(serverWorker);
        ScheduleServerProperty.LoggerProperty logger = serverProperty.getLogger();
        server.setLoggerLevel(logger.getLevel());
        server.setLoggerName(logger.getName());
        this.startDaemonAwaitThread(server);
        return server;
    }

    private void startDaemonAwaitThread(ScheduleJobServer scheduleJobServer) {
        Thread awaitThread = new Thread(scheduleJobServer::start);
        awaitThread.setName("ScheduleServer-Thread");
        awaitThread.setContextClassLoader(this.getClass().getClassLoader());
        awaitThread.setDaemon(false);
        awaitThread.start();
    }
}
