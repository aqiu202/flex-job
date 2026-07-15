package com.github.aqiu202.sched.server.schedule;

import com.github.aqiu202.sched.core.job.ServerTaskFunction;
import com.github.aqiu202.sched.core.schedule.AbstractScheduler;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;
import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.server.job.ServerJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.Nonnull;

public class SimpleServerScheduler extends AbstractScheduler implements ServerScheduler {

    private static final Logger log = LoggerFactory.getLogger(SimpleServerScheduler.class);

    public SimpleServerScheduler(@Nonnull ScheduleTaskFactory scheduleTaskFactory) {
        super(scheduleTaskFactory);
    }

    @Override
    public ScheduleTask<?,?> schedule(ServerJob serverJob, Trigger trigger, boolean autoStart) {
        ServerTaskFunction stf = serverJob.getFunction();
        TaskContext taskContext = stf.getTaskContext();
        String taskId = taskContext.getTaskId();
        ScheduleTask<?,?> scheduleTask = this.getScheduleTaskFactory().create(taskId, serverJob, trigger, taskContext.getTaskParameters());
        log.debug("正在添加定时任务：{}", scheduleTask);
        this.taskMap.put(taskId, scheduleTask);
        if (autoStart) {
            scheduleTask.start();
        }
        return scheduleTask;

    }

    @Override
    public void start(String taskId) {
        ScheduleTask<?,?> task = this.findById(taskId);
        if (task != null) {
            log.debug("定时任务开始执行调度：{}", task);
            task.start();
        }
    }
}
