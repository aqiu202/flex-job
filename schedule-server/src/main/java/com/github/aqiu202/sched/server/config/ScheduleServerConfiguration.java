package com.github.aqiu202.sched.server.config;

import com.github.aqiu202.flex.core.serialize.MessageSerializerMode;
import com.github.aqiu202.flex.server.prop.FlexServerConfiguration;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;
import com.github.aqiu202.sched.server.client.*;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.data.TestTaskRecordStore;
import com.github.aqiu202.sched.server.job.JobStore;
import com.github.aqiu202.sched.server.job.RAMJobStore;
import com.github.aqiu202.sched.server.lb.ClientSelectors;
import com.github.aqiu202.sched.server.task.RAMTaskStore;
import com.github.aqiu202.sched.server.task.TaskStore;

import java.time.Duration;
import java.util.List;

public class ScheduleServerConfiguration extends FlexServerConfiguration {

    private int schedulerThreads = Runtime.getRuntime().availableProcessors() * 2;
    private int workThreads = ScheduleTaskFactory.DEFAULT_WORKER_POOL_SIZE;
    private ClientSelector clientSelector = ClientSelectors.POLLING;
    private TaskRecordStore taskRecordStore = new TestTaskRecordStore();
    private Duration advanceDuration = Duration.ZERO;
    private MessageSerializerMode serializerMode = MessageSerializerMode.JSON;
    private JobStore jobStore = new RAMJobStore();
    private TaskStore taskStore = new RAMTaskStore();
    private ClientStore clientStore = new RAMClientStore();
    private ClientJobStore clientJobStore = new RAMClientJobStore();
    private List<String> scanPackages;

    public ClientSelector getClientSelector() {
        return clientSelector;
    }

    public void setClientSelector(ClientSelector clientSelector) {
        this.clientSelector = clientSelector;
    }

    public int getSchedulerThreads() {
        return schedulerThreads;
    }

    public void setSchedulerThreads(int schedulerThreads) {
        this.schedulerThreads = schedulerThreads;
    }

    public int getWorkThreads() {
        return workThreads;
    }

    public void setWorkThreads(int workThreads) {
        this.workThreads = workThreads;
    }

    public Duration getAdvanceDuration() {
        return advanceDuration;
    }

    public void setAdvanceDuration(Duration advanceDuration) {
        this.advanceDuration = advanceDuration;
    }

    public MessageSerializerMode getSerializerMode() {
        return serializerMode;
    }

    public void setSerializerMode(MessageSerializerMode serializerMode) {
        this.serializerMode = serializerMode;
    }

    public JobStore getJobStore() {
        return jobStore;
    }

    public void setJobStore(JobStore jobStore) {
        this.jobStore = jobStore;
    }

    public TaskStore getTaskStore() {
        return taskStore;
    }

    public void setTaskStore(TaskStore taskStore) {
        this.taskStore = taskStore;
    }

    public TaskRecordStore getTaskRecordStore() {
        return taskRecordStore;
    }

    public void setTaskRecordStore(TaskRecordStore taskRecordStore) {
        this.taskRecordStore = taskRecordStore;
    }

    public ClientStore getClientStore() {
        return clientStore;
    }

    public void setClientStore(ClientStore clientStore) {
        this.clientStore = clientStore;
    }

    public void setClientJobStore(ClientJobStore clientJobStore) {
        this.clientJobStore = clientJobStore;
    }

    public ClientJobStore getClientJobStore() {
        return clientJobStore;
    }

    public List<String> getScanPackages() {
        return scanPackages;
    }

    public void setScanPackages(List<String> scanPackages) {
        this.scanPackages = scanPackages;
    }
}
