package com.github.aqiu202.sched.core.schedule;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class SimpleSchedulerManager<T extends ScheduleTaskManager> implements SchedulerManager<T> {

    private final Map<String, T> schedulerMap = new HashMap<>();
    private T defaultScheduler;

    public void setDefaultScheduler(T defaultScheduler) {
        this.defaultScheduler = defaultScheduler;
    }

    @Override
    public T getDefaultScheduler() {
        return this.defaultScheduler;
    }

    @Override
    public T getScheduler(String schedulerName) {
        return this.schedulerMap.get(schedulerName);
    }

    @Override
    public boolean contains(String schedulerName) {
        return this.schedulerMap.containsKey(schedulerName);
    }

    @Override
    public Collection<T> getAllSchedulers() {
        return this.schedulerMap.values();
    }

    @Override
    public void register(String name, T scheduler) {
        this.schedulerMap.put(name, scheduler);
    }

    @Override
    public void remove(String name) {
        this.schedulerMap.remove(name);
    }
}
