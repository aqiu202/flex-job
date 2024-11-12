package com.github.aqiu202.sched.core.schedule;

import java.util.Collection;

public interface SchedulerManager<T extends ScheduleTaskManager> {

    T getDefaultScheduler();

    T getScheduler(String schedulerName);

    boolean contains(String schedulerName);

    Collection<T> getAllSchedulers();

    void register(String name, T scheduler);

    void remove(String name);
}
