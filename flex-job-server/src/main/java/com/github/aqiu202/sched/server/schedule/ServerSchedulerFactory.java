package com.github.aqiu202.sched.server.schedule;

import com.github.aqiu202.sched.core.clock.OffsetClockProvider;
import com.github.aqiu202.sched.core.schedule.AbstractSchedulerFactory;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerSchedulerFactory extends AbstractSchedulerFactory<ServerScheduler> {

    public ServerSchedulerFactory() {
        this(ScheduleTaskFactory.DEFAULT_WORKER_POOL_SIZE);
    }

    public ServerSchedulerFactory(ExecutorService executor) {
        super(executor);
    }

    public ServerSchedulerFactory(int nThreads) {
        super(Executors.newFixedThreadPool(nThreads));
    }

    private Duration advanceDuration = Duration.ZERO;

    /**
     * 调度的执行线程数
     */
    private int schedulerThreads = Runtime.getRuntime().availableProcessors() * 2;

    public int getSchedulerThreads() {
        return schedulerThreads;
    }

    public void setSchedulerThreads(int schedulerThreads) {
        this.schedulerThreads = schedulerThreads;
    }

    public Duration getAdvanceDuration() {
        return advanceDuration;
    }

    public void setAdvanceDuration(Duration advanceDuration) {
        if (advanceDuration == null) {
            advanceDuration = Duration.ZERO;
        }
        this.advanceDuration = advanceDuration;
    }

    @Override
    public ServerScheduler createScheduler(ExecutorService executor) {
        ScheduleTaskFactory scheduleTaskFactory = new SimpleServerScheduleTaskFactory(executor);
        scheduleTaskFactory.setClockProvider(OffsetClockProvider.of(this.getAdvanceDuration()));
        scheduleTaskFactory.setSchedulerThreads(this.getSchedulerThreads());
        return new SimpleServerScheduler(scheduleTaskFactory);
    }

}
