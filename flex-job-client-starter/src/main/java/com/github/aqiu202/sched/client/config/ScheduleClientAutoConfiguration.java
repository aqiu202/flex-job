package com.github.aqiu202.sched.client.config;

import com.github.aqiu202.flex.core.addr.IPAddress;
import com.github.aqiu202.flex.core.addr.ServerAddress;
import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.sched.client.ScheduleJobClient;
import com.github.aqiu202.sched.client.anno.parser.AnnotationScheduledTaskParser;
import com.github.aqiu202.sched.client.log.ClientJobLoggerFactory;
import com.github.aqiu202.sched.client.log.SimpleClientJobLoggerFactory;
import com.github.aqiu202.sched.client.parser.SpringAnnotationScheduledTaskParser;
import com.github.aqiu202.sched.client.parser.SpringMethodInvokerFactory;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.schedule.LocaleScheduler;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;
import com.github.aqiu202.sched.core.schedule.Scheduler;
import com.github.aqiu202.sched.core.schedule.Task;
import com.github.aqiu202.sched.core.task.SimpleScheduleTaskFactory;
import com.github.aqiu202.flex.util.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.server.autoconfigure.ServerProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;

import java.util.List;
import java.util.stream.Collectors;

@Configuration
@ConditionalOnProperty(name = "schedule-client.enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(ScheduleClientProperty.class)
public class ScheduleClientAutoConfiguration {
    
    @Bean
    public SpringMethodInvokerFactory methodInvokerFactory() {
        return new SpringMethodInvokerFactory();
    }

    @Bean
    public AnnotationScheduledTaskParser annotationScheduledTaskParser(SpringMethodInvokerFactory methodInvokerFactory) {
        return new SpringAnnotationScheduledTaskParser(methodInvokerFactory);
    }

    @Bean
    public ScheduledJobMethodProcessor scheduledJobMethodProcessor(AnnotationScheduledTaskParser parser) {
        return new ScheduledJobMethodProcessor(parser);
    }

    @Configuration
    @ConditionalOnProperty(name = "schedule-client.offline", havingValue = "false", matchIfMissing = true)
    static class OnlineClientAutoConfiguration {

        @Bean
        public ScheduleJobClient scheduleClient(List<Task<?,?>> tasks,
                                                ConfigurableEnvironment environment,
                                                ServerProperties serverProperties,
                                                ScheduleClientProperty clientProperty) {
            Integer port = serverProperties.getPort();
            IPAddress webEndpoint = new IPAddress(port);
            String name = this.generateClient(clientProperty, environment, webEndpoint);
            ScheduleClientConfiguration clientConfig = new ScheduleClientConfiguration();
            clientConfig.setRetryDelay(clientProperty.getRetryDelay());
            clientConfig.setWeight(clientProperty.getWeight());
            clientConfig.setName(name);
            clientConfig.setScheduleThreads(clientProperty.getScheduleThreads());
            clientConfig.setWorkThreads(clientProperty.getWorkThreads());
            clientConfig.setSerializerMode(clientProperty.getSerializerMode());
            clientConfig.setServerAddress(clientProperty.getServerAddress());
            clientConfig.setLogger(clientProperty.getLogger());
            ScheduleJobClient client = new ScheduleJobClient(clientConfig);
            List<Job<?>> jobs = tasks.stream()
                    .map(Task::getJob)
                    .distinct().collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(jobs)) {
                client.getJobStorage().addJobs(jobs);
            }
            this.connectWithDaemonThread(client);
            return client;
        }

        private void connectWithDaemonThread(ScheduleJobClient client) {
//            Thread daemonThread = new Thread(client::start);
            Thread daemonThread = new Thread(client::start);
            daemonThread.setName("ScheduleClient-Thread");
            daemonThread.setDaemon(true);
            daemonThread.start();
        }

        private String generateClientAddress(ServerAddress address) {
            return String.format("%s:%d", address.getHost(), address.getPort());
        }

        private String generateClient(ScheduleClientProperty clientProperty,
                                      Environment environment, ServerAddress address) {
            String name = clientProperty.getName();
            if (StringUtils.isBlank(name)) {
                name = environment.getProperty("spring.application.name");
            }
            String applicationName = StringUtils.isNotBlank(name) ? name : "application";
            return String.format("%s(%s)", applicationName, this.generateClientAddress(address));
        }

        @Bean
        public ClientJobLoggerFactory clientJobLoggerFactory(ScheduleJobClient client) {
            return new SimpleClientJobLoggerFactory(client);
        }

    }

    @Configuration
    @ConditionalOnProperty(name = "schedule-client.offline", havingValue = "true")
    static class OfflineClientAutoConfiguration {

        @Bean
        @ConditionalOnMissingBean(ScheduleTaskFactory.class)
        public ScheduleTaskFactory scheduleTaskFactory(ScheduleClientProperty clientProperty) {
            SimpleScheduleTaskFactory scheduleTaskFactory = new SimpleScheduleTaskFactory(clientProperty.getWorkThreads());
            scheduleTaskFactory.setSchedulerThreads(clientProperty.getScheduleThreads());
            return scheduleTaskFactory;
        }

        @Bean
        public Scheduler scheduler(List<Task<?,?>> tasks,
                                   ScheduleTaskFactory scheduleTaskFactory) {
            LocaleScheduler scheduler = new LocaleScheduler(scheduleTaskFactory);
            tasks.forEach(scheduler::schedule);
            return scheduler;
        }
    }


}
