package com.github.aqiu202.sched.client.config;

import com.github.aqiu202.flex.core.addr.IPAddress;
import com.github.aqiu202.flex.core.prop.LogLevel;
import com.github.aqiu202.flex.core.prop.LoggerProperty;
import com.github.aqiu202.flex.core.serialize.MessageSerializerMode;
import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.flex.util.StringUtils;
import com.github.aqiu202.sched.client.ScheduleJobClient;
import com.github.aqiu202.sched.client.handler.JobTriggerHandler;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

/**
 * {@link ScheduleJobClient} 的 Builder 构造器，风格对齐
 * {@link com.github.aqiu202.sched.server.config.ScheduleJobServerBuilder}。
 */
public class ScheduleJobClientBuilder {

    private static final int DEFAULT_SERVER_PORT = 9099;

    private static final LoggerProperty DEFAULT_LOGGER =
            new LoggerProperty(ScheduleJobClient.DEFAULT_CLIENT_LOGGER_NAME, LogLevel.DEBUG);

    private String name;
    private Integer weight;
    private Integer workThreads;
    private Integer scheduleThreads;
    private Long retryDelay;
    private ExecutorService jobExecutor;
    private OnceScheduler onceScheduler;
    private IPAddress serverAddress = new IPAddress(DEFAULT_SERVER_PORT);
    private MessageSerializerMode serializerMode;
    private LoggerProperty logger = DEFAULT_LOGGER;

    private JobTriggerHandler jobTriggerHandler;
    private final List<Job<?>> jobs = new ArrayList<>();

    public ScheduleJobClientBuilder name(String name) {
        if (StringUtils.isNotBlank(name)) {
            this.name = name;
        }
        return this;
    }

    public ScheduleJobClientBuilder weight(int weight) {
        this.weight = weight;
        return this;
    }

    public ScheduleJobClientBuilder workThreads(int workThreads) {
        this.workThreads = workThreads;
        return this;
    }

    public ScheduleJobClientBuilder scheduleThreads(int scheduleThreads) {
        this.scheduleThreads = scheduleThreads;
        return this;
    }

    public ScheduleJobClientBuilder retryDelay(long retryDelay) {
        this.retryDelay = retryDelay < 0 ? 0 : retryDelay;
        return this;
    }

    public ScheduleJobClientBuilder jobExecutor(ExecutorService jobExecutor) {
        if (jobExecutor != null) {
            this.jobExecutor = jobExecutor;
        }
        return this;
    }

    public ScheduleJobClientBuilder onceScheduler(OnceScheduler onceScheduler) {
        if (onceScheduler != null) {
            this.onceScheduler = onceScheduler;
        }
        return this;
    }

    public ScheduleJobClientBuilder serverAddress(IPAddress serverAddress) {
        if (serverAddress != null) {
            this.serverAddress = serverAddress;
        }
        return this;
    }

    public ScheduleJobClientBuilder serverAddress(String host, int port) {
        return this.serverAddress(new IPAddress(host, port));
    }

    public ScheduleJobClientBuilder serverAddress(int port) {
        return this.serverAddress(new IPAddress(port));
    }

    public ScheduleJobClientBuilder messageSerializerMode(MessageSerializerMode serializerMode) {
        if (serializerMode != null) {
            this.serializerMode = serializerMode;
        }
        return this;
    }

    public ScheduleJobClientBuilder logger(LoggerProperty logger) {
        if (logger != null) {
            this.logger = logger;
        }
        return this;
    }

    public ScheduleJobClientBuilder logger(Consumer<LoggerProperty> logger) {
        if (this.logger == null) {
            this.logger = DEFAULT_LOGGER;
        }
        logger.accept(this.logger);
        return this;
    }

    public ScheduleJobClientBuilder jobTriggerHandler(JobTriggerHandler jobTriggerHandler) {
        this.jobTriggerHandler = jobTriggerHandler;
        return this;
    }

    public ScheduleJobClientBuilder addJobs(Job<?>... jobs) {
        if (jobs != null && jobs.length > 0) {
            this.jobs.addAll(Arrays.asList(jobs));
        }
        return this;
    }

    public ScheduleJobClientBuilder addJobs(List<Job<?>> jobs) {
        if (CollectionUtils.isNotEmpty(jobs)) {
            this.jobs.addAll(jobs);
        }
        return this;
    }

    public ScheduleJobClient build() {
        ScheduleClientConfiguration configuration = new ScheduleClientConfiguration();
        if (StringUtils.isNotBlank(this.name)) {
            configuration.setName(this.name);
        }
        if (this.weight != null) {
            configuration.setWeight(this.weight);
        }
        if (this.workThreads != null) {
            configuration.setWorkThreads(this.workThreads);
        }
        if (this.scheduleThreads != null) {
            configuration.setScheduleThreads(this.scheduleThreads);
        }
        if (this.retryDelay != null) {
            configuration.setRetryDelay(this.retryDelay);
        }
        if (this.jobExecutor != null) {
            configuration.setJobExecutor(this.jobExecutor);
        }
        if (this.onceScheduler != null) {
            configuration.setOnceScheduler(this.onceScheduler);
        }
        if (this.serverAddress != null) {
            configuration.setServerAddress(this.serverAddress);
        }
        if (this.serializerMode != null) {
            configuration.setSerializerMode(this.serializerMode);
        }
        if (this.logger != null) {
            configuration.setLogger(this.logger);
        }
        ScheduleJobClient client = new ScheduleJobClient(configuration);
        if (this.jobTriggerHandler != null) {
            client.setJobTriggerHandler(this.jobTriggerHandler);
        }
        if (CollectionUtils.isNotEmpty(this.jobs)) {
            client.getJobStorage().addJobs(this.jobs);
        }
        return client;
    }
}
