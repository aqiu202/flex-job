package com.github.aqiu202.sched.client.config;

import com.github.aqiu202.flex.core.prop.FlexClientConfiguration;
import com.github.aqiu202.sched.core.schedule.ExecutorOnceScheduler;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScheduleClientConfiguration extends FlexClientConfiguration {

    private static final int DEFAULT_WORK_THREADS = Runtime.getRuntime().availableProcessors() * 2;
    private static final int DEFAULT_SCHEDULE_THREADS = 2;

    private ExecutorService jobExecutor = Executors.newFixedThreadPool(ScheduleTaskFactory.DEFAULT_WORKER_POOL_SIZE);
    private OnceScheduler onceScheduler = new ExecutorOnceScheduler();
    private long retryDelay = 10_000L;
    /**
     * 定时任务执行线程数量 默认CPU核数的2倍
     */
    private int workThreads = DEFAULT_WORK_THREADS;
    /**
     * 定时任务调度线程数量 默认 2
     */
    private int scheduleThreads = DEFAULT_SCHEDULE_THREADS;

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

    public ExecutorService getJobExecutor() {
        return jobExecutor;
    }

    public void setJobExecutor(ExecutorService jobExecutor) {
        this.jobExecutor = jobExecutor;
    }

    public OnceScheduler getOnceScheduler() {
        return onceScheduler;
    }

    public void setOnceScheduler(OnceScheduler onceScheduler) {
        this.onceScheduler = onceScheduler;
    }

    public long getRetryDelay() {
        return retryDelay;
    }

    public void setRetryDelay(long retryDelay) {
        this.retryDelay = retryDelay;
    }
}
