package com.github.aqiu202.sched.server.config;

import com.github.aqiu202.sched.server.ScheduleJobServer;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.job.JobStore;
import com.github.aqiu202.sched.server.task.TaskStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(ScheduleServerProperty.class)
@ConditionalOnProperty(name = "schedule-server.enabled", havingValue = "true", matchIfMissing = true)
public class ScheduleServerAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(ScheduleJobServer.class)
    public ScheduleJobServer scheduleJobServer(
            ScheduleServerProperty serverProperty,
            @Autowired(required = false) JobStore jobStore,
            @Autowired(required = false) TaskStore taskStore,
            @Autowired(required = false) TaskRecordStore taskRecordStore) {
        ScheduleJobServer server = new ScheduleJobServerBuilder()
                .messageSerializerName(serverProperty.getSerializerMode())
                .contextPath(serverProperty.getContextPath())
                .port(serverProperty.getPort())
                .workThreads(serverProperty.getWorkThreads())
                .schedulerThreads(serverProperty.getScheduleThreads())
                .jobStore(jobStore)
                .taskStore(taskStore)
                .taskRecordStore(taskRecordStore)
                .advanceDuration(serverProperty.getAdvanceDuration())
                .clientSelector(serverProperty.getLoadBalanceStrategy().getClientSelector())
                .logger(serverProperty.getLogger())
                .build();
        this.startAwaitThread(server);
        return server;
    }

    private void startAwaitThread(ScheduleJobServer scheduleJobServer) {
        Thread awaitThread = new Thread(scheduleJobServer::start);
        awaitThread.setName("ScheduleServer-Thread");
        awaitThread.setContextClassLoader(this.getClass().getClassLoader());
        awaitThread.setDaemon(false);
        awaitThread.start();
    }
}
