package com.github.aqiu202.sched.core.schedule;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExecutorOnceScheduler extends AbstractOnceScheduler {

    public static final int DEFAULT_SCHEDULE_POOL_SIZE = 2;

    private ScheduledExecutorService executor;
    private final int corePoolSize;

    public ExecutorOnceScheduler() {
        this(DEFAULT_SCHEDULE_POOL_SIZE);
    }

    public ExecutorOnceScheduler(int corePoolSize) {
        this.corePoolSize = corePoolSize;
        this.executor = Executors.newScheduledThreadPool(corePoolSize);
    }

    @Override
    public void schedule(Runnable runnable, long delay, TimeUnit timeUnit) {
        // 未暂停但是已经取消的状态不执行任务
        if (!this.isPaused() && this.isCanceled()) {
            return;
        }
        this.executor.schedule(runnable, delay, timeUnit);
    }

    @Override
    public void pause() {
        this.paused = true;
        this.cancel(true);
    }

    @Override
    public void resume() {
        this.paused = false;
        this.executor = Executors.newScheduledThreadPool(this.corePoolSize);
        this.canceled = false;
    }

    @Override
    public void cancel(boolean forceCancel) {
        if (!this.isCanceled()) {
            this.canceled = true;
            if (forceCancel) {
                this.executor.shutdownNow();
            } else {
                this.executor.shutdown();
            }
        }
    }
}
