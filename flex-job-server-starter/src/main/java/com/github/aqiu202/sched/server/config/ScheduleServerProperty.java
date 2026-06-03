package com.github.aqiu202.sched.server.config;

import com.github.aqiu202.flex.core.prop.LogLevel;
import com.github.aqiu202.flex.core.prop.LoggerProperty;
import com.github.aqiu202.flex.core.serialize.MessageSerializerMode;
import com.github.aqiu202.sched.server.ScheduleJobServer;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "schedule-server")
public class ScheduleServerProperty {

    private static final int DEFAULT_WORK_THREADS = Runtime.getRuntime().availableProcessors() * 2;
    private static final int DEFAULT_SCHEDULE_THREADS = Runtime.getRuntime().availableProcessors() * 2;
    /**
     * 是否启用Schedule Server
     */
    private boolean enabled = true;
    /**
     * 端口 默认9099
     */
    private int port = ScheduleJobServer.DEFAULT_PORT;
    /**
     * 定时任务下派执行线程数量 默认CPU核数的2倍
     */
    private int workThreads = DEFAULT_WORK_THREADS;
    /**
     * 定时任务调度线程数量 默认CPU核数的2倍
     */
    private int scheduleThreads = DEFAULT_SCHEDULE_THREADS;
    /**
     * 是否启用Jpa持久化存储
     */
    private boolean enableJpa = false;
    /**
     * 负载均衡策略
     */
    private ScheduleLoadBalanceStrategy loadBalanceStrategy = ScheduleLoadBalanceStrategy.WEIGHTED;

    /**
     * 报文序列化名称
     */
    private MessageSerializerMode serializerMode = MessageSerializerMode.PROTOSTUFF;
    /**
     * 开启预下派模式，提前下派时长，默认3秒钟
     */
    private Duration advanceDuration = Duration.parse("PT3S");

    /**
     * Server Context-Path配置
     */
    private String contextPath;

    /**
     * 属性配置
     */
    private Map<String, String> properties = new HashMap<>();

    /**
     * 服务端日志配置
     */
    @NestedConfigurationProperty
    private LoggerProperty logger = new LoggerProperty(ScheduleJobServer.DEFAULT_SERVER_LOGGER_NAME, LogLevel.DEBUG);

    public LoggerProperty getLogger() {
        return logger;
    }

    public void setLogger(LoggerProperty logger) {
        this.logger = logger;
    }

    public Map<String, String> getProperties() {
        return properties;
    }

    public void setProperties(Map<String, String> properties) {
        this.properties = properties;
    }

    public String getContextPath() {
        return contextPath;
    }

    public void setContextPath(String contextPath) {
        this.contextPath = contextPath;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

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

    public boolean isEnableJpa() {
        return enableJpa;
    }

    public void setEnableJpa(boolean enableJpa) {
        this.enableJpa = enableJpa;
    }

    public ScheduleLoadBalanceStrategy getLoadBalanceStrategy() {
        return loadBalanceStrategy;
    }

    public void setLoadBalanceStrategy(ScheduleLoadBalanceStrategy loadBalanceStrategy) {
        this.loadBalanceStrategy = loadBalanceStrategy;
    }

    public MessageSerializerMode getSerializerMode() {
        return serializerMode;
    }

    public void setSerializerMode(MessageSerializerMode serializerMode) {
        this.serializerMode = serializerMode;
    }

    public Duration getAdvanceDuration() {
        return advanceDuration;
    }

    public void setAdvanceDuration(Duration advanceDuration) {
        this.advanceDuration = advanceDuration;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
