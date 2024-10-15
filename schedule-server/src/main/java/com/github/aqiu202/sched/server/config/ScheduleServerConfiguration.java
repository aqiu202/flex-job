package com.github.aqiu202.sched.server.config;

import com.github.aqiu202.flex.core.prop.FlexServerConfiguration;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.server.lb.ClientSelectors;
import com.github.aqiu202.sched.server.schedule.SimpleServerSchedulerFactory;

import java.time.Duration;
import java.util.List;

public class ScheduleServerConfiguration extends FlexServerConfiguration {

    private ClientSelector clientSelector = ClientSelectors.POLLING;
    private SimpleServerSchedulerFactory schedulerFactory = new SimpleServerSchedulerFactory();
    private Integer schedulerThreads;
    private Integer workThreads;
    private Duration advanceDuration = Duration.ZERO;
    private List<String> scanPackages;

    public ClientSelector getClientSelector() {
        return clientSelector;
    }

    public void setClientSelector(ClientSelector clientSelector) {
        this.clientSelector = clientSelector;
    }

    public SimpleServerSchedulerFactory getSchedulerFactory() {
        return schedulerFactory;
    }

    public void setSchedulerFactory(SimpleServerSchedulerFactory schedulerFactory) {
        this.schedulerFactory = schedulerFactory;
    }

    public Integer getSchedulerThreads() {
        return schedulerThreads;
    }

    public void setSchedulerThreads(Integer schedulerThreads) {
        this.schedulerThreads = schedulerThreads;
    }

    public Integer getWorkThreads() {
        return workThreads;
    }

    public void setWorkThreads(Integer workThreads) {
        this.workThreads = workThreads;
    }

    public Duration getAdvanceDuration() {
        return advanceDuration;
    }

    public void setAdvanceDuration(Duration advanceDuration) {
        this.advanceDuration = advanceDuration;
    }

    public List<String> getScanPackages() {
        return scanPackages;
    }

    public void setScanPackages(List<String> scanPackages) {
        this.scanPackages = scanPackages;
    }
}
