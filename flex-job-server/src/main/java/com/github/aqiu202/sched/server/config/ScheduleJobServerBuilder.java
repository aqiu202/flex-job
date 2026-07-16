package com.github.aqiu202.sched.server.config;

import com.github.aqiu202.flex.core.prop.LogLevel;
import com.github.aqiu202.flex.core.prop.LoggerProperty;
import com.github.aqiu202.flex.core.serialize.MessageSerializerMode;
import com.github.aqiu202.flex.server.http.path.PathUtils;
import com.github.aqiu202.flex.util.StringUtils;
import com.github.aqiu202.sched.server.ScheduleJobServer;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.server.client.ClientStore;
import com.github.aqiu202.sched.server.controller.TaskController;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.job.JobStore;
import com.github.aqiu202.sched.server.task.TaskStore;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import static com.github.aqiu202.flex.core.prop.LoggerProperty.DEFAULT_LOGGER_NAME;


public class ScheduleJobServerBuilder {
    private static final LoggerProperty DEFAULT_LOGGER = new LoggerProperty(ScheduleJobServer.DEFAULT_SERVER_LOGGER_NAME, LogLevel.DEBUG);
    private ClientSelector clientSelector;
    private Duration advanceDuration;
    private MessageSerializerMode serializerMode;
    private Integer schedulerThreads;
    private Integer workThreads;
    private JobStore jobStore;
    private TaskStore taskStore;
    private TaskRecordStore taskRecordStore;
    private ClientStore clientStore;
    private String contextPath;
    private Integer port = 9099;
    private LoggerProperty logger = DEFAULT_LOGGER;

    private List<String> basePackages = new ArrayList<>(Collections.singletonList(TaskController.class.getPackage().getName()));

    public ScheduleJobServerBuilder clientSelector(ClientSelector clientSelector) {
        if (clientSelector != null) {
            this.clientSelector = clientSelector;
        }
        return this;
    }

    public ScheduleJobServerBuilder workThreads(int workThreads) {
        this.workThreads = workThreads;
        return this;
    }

    public ScheduleJobServerBuilder schedulerThreads(int schedulerThreads) {
        this.schedulerThreads = schedulerThreads;
        return this;
    }

    public ScheduleJobServerBuilder advanceDuration(Duration advanceDuration) {
        if (advanceDuration != null) {
            this.advanceDuration = advanceDuration;
        }
        return this;
    }

    public ScheduleJobServerBuilder taskRecordStore(TaskRecordStore taskRecordStore) {
        if (taskRecordStore != null) {
            this.taskRecordStore = taskRecordStore;
        }
        return this;
    }

    public ScheduleJobServerBuilder jobStore(JobStore jobStore) {
        this.jobStore = jobStore;
        return this;
    }

    public ScheduleJobServerBuilder taskStore(TaskStore taskStore) {
        this.taskStore = taskStore;
        return this;
    }

    public ScheduleJobServerBuilder clientStore(ClientStore clientStore) {
        this.clientStore = clientStore;
        return this;
    }

    public ScheduleJobServerBuilder messageSerializerName(MessageSerializerMode messageSerializerName) {
        if (messageSerializerName != null) {
            this.serializerMode = messageSerializerName;
        }
        return this;
    }

    public ScheduleJobServerBuilder contextPath(String contextPath) {
        if (StringUtils.isNotBlank(contextPath)) {
            this.contextPath = PathUtils.resolveRootPath(contextPath);
        }
        return this;
    }

    public ScheduleJobServerBuilder port(int port) {
        this.port = port;
        return this;
    }

    public ScheduleJobServerBuilder logger(LoggerProperty logger) {
        this.logger = logger;
        return this;
    }

    public ScheduleJobServerBuilder logger(Consumer<LoggerProperty> logger) {
        if (this.logger == null) {
            this.logger = DEFAULT_LOGGER;
        }
        logger.accept(this.logger);
        return this;
    }

    public ScheduleJobServerBuilder addBasePackages(String... basePackages) {
        if (basePackages != null && basePackages.length > 0) {
            this.basePackages.addAll(Arrays.asList(basePackages));
        }
        return this;
    }

    public ScheduleJobServer build() {
        ScheduleServerConfiguration configuration = new ScheduleServerConfiguration();
        if (this.workThreads != null) {
            configuration.setWorkThreads(this.workThreads);
        }
        if (this.schedulerThreads != null) {
            configuration.setSchedulerThreads(this.schedulerThreads);
        }
        if (this.advanceDuration != null) {
            configuration.setAdvanceDuration(this.advanceDuration);
        }
        if (this.serializerMode != null) {
            configuration.setSerializerMode(this.serializerMode);
        }
        if (this.clientSelector != null) {
            configuration.setClientSelector(this.clientSelector);
        }
        if (this.jobStore != null) {
            configuration.setJobStore(this.jobStore);
        }
        if (this.taskStore != null) {
            configuration.setTaskStore(this.taskStore);
        }
        if (this.clientStore != null) {
            configuration.setClientStore(this.clientStore);
        }
        if (this.taskRecordStore != null) {
            configuration.setTaskRecordStore(this.taskRecordStore);
        }
        if (StringUtils.isNotBlank(this.contextPath)) {
            configuration.setContextPath(this.contextPath);
        }
        if (this.port != null) {
            configuration.setPort(this.port);
        }
        if (this.logger != null) {
            configuration.setLogger(this.logger);
        }
        configuration.setBasePackages(this.basePackages);
        return new ScheduleJobServer(configuration);
    }

}

