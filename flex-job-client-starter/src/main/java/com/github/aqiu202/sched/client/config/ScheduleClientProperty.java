package com.github.aqiu202.sched.client.config;

import com.github.aqiu202.flex.core.addr.IPAddress;
import com.github.aqiu202.flex.core.prop.LogLevel;
import com.github.aqiu202.flex.core.prop.LoggerProperty;
import com.github.aqiu202.flex.core.serialize.MessageSerializerMode;
import com.github.aqiu202.sched.client.ScheduleJobClient;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

@ConfigurationProperties(prefix = "schedule-client")
public class ScheduleClientProperty {

    private static final int DEFAULT_WORK_THREADS = Runtime.getRuntime().availableProcessors() * 2;
    private static final int DEFAULT_SCHEDULE_THREADS = 2;

    /**
     * 端口 默认9099
     */
    private final int DEFAULT_SERVER_PORT = 9099;
    /**
     * 定时任务执行线程数量 默认CPU核数的2倍
     */
    private int workThreads = DEFAULT_WORK_THREADS;
    /**
     * 定时任务调度线程数量 默认 2
     */
    private int scheduleThreads = DEFAULT_SCHEDULE_THREADS;
    /**
     * 轮询权重，为0时不参与任务执行，默认1
     */
    private int weight = 1;
    /**
     * 是否启用ScheduleJob客户端
     */
    private boolean enabled = true;
    /**
     * 客户端名称
     */
    private String name;

    /**
     * 报文序列化名称
     */
    private MessageSerializerMode serializerMode = MessageSerializerMode.PROTOSTUFF;
    /**
     * 客户端断开后重试的延迟时间（单位毫秒），默认10秒
     */
    private long retryDelay = 10000L;
    /**
     * 是否启用离线模式，离线模式下不连接服务端，本机执行定时任务
     */
    private boolean offline = false;
    /**
     * 是否支持初始化任务扫描，默认只扫描Job
     */
    private boolean supportInitializedTask;
    /**
     * 服务端配置
     */
    @NestedConfigurationProperty
    private IPAddress serverAddress = new IPAddress(DEFAULT_SERVER_PORT);

    /**
     * 客户端日志配置
     */
    @NestedConfigurationProperty
    private LoggerProperty logger = new LoggerProperty(ScheduleJobClient.DEFAULT_CLIENT_LOGGER_NAME, LogLevel.DEBUG);

    public int getWorkThreads() {
        return workThreads;
    }

    public void setWorkThreads(int workThreads) {
        this.workThreads = workThreads;
    }

    public int getScheduleThreads() {
        return scheduleThreads;
    }

    public void setScheduleThreads(int scheduleThreads) {
        this.scheduleThreads = scheduleThreads;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MessageSerializerMode getSerializerMode() {
        return serializerMode;
    }

    public void setSerializerMode(MessageSerializerMode serializerMode) {
        this.serializerMode = serializerMode;
    }

    public long getRetryDelay() {
        return retryDelay;
    }

    public void setRetryDelay(long retryDelay) {
        if (retryDelay < 0) {
            retryDelay = 0;
        }
        this.retryDelay = retryDelay;
    }

    public boolean isOffline() {
        return offline;
    }

    public void setOffline(boolean offline) {
        this.offline = offline;
    }

    public boolean isSupportInitializedTask() {
        return supportInitializedTask;
    }

    public void setSupportInitializedTask(boolean supportInitializedTask) {
        this.supportInitializedTask = supportInitializedTask;
    }

    public IPAddress getServerAddress() {
        return serverAddress;
    }

    public void setServerAddress(IPAddress serverAddress) {
        this.serverAddress = serverAddress;
    }

    public LoggerProperty getLogger() {
        return logger;
    }

    public void setLogger(LoggerProperty logger) {
        this.logger = logger;
    }

}
