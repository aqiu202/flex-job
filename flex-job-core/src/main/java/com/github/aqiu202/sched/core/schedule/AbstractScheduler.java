package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.exp.NoKeyException;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.task.SimpleScheduleTaskFactory;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;

public abstract class AbstractScheduler implements ScheduleTaskManager {

    private static final Logger log = LoggerFactory.getLogger(AbstractScheduler.class);

    protected final Map<String, ScheduleTask<?,?>> taskMap = new ConcurrentHashMap<>();

    private final ScheduleTaskFactory scheduleTaskFactory;

    protected AbstractScheduler(@Nonnull ScheduleTaskFactory scheduleTaskFactory) {
        this.scheduleTaskFactory = scheduleTaskFactory;
    }

    protected AbstractScheduler() {
        this(new SimpleScheduleTaskFactory());
    }

    protected AbstractScheduler(ExecutorService executor) {
        this.scheduleTaskFactory = new SimpleScheduleTaskFactory(executor);
    }

    protected AbstractScheduler(int nThreads) {
        this.scheduleTaskFactory = new SimpleScheduleTaskFactory(nThreads);
    }

    @Override
    @Nonnull
    public ScheduleTaskFactory getScheduleTaskFactory() {
        return scheduleTaskFactory;
    }

    @Override
    public Map<String, ScheduleTask<?,?>> findAllTask() {
        return this.taskMap;
    }

    @Nullable
    @Override
    public ScheduleTask<?,?> findById(String taskId) {
        return this.taskMap.get(taskId);
    }

    @Override
    public ScheduleTask<?,?> schedule(Task<?,?> task) {
        log.debug("正在安排执行定时任务：{}", task);
        JobKey jobKey = task.getJob().getKey();
        if (jobKey == null) {
            throw new NoKeyException("Job Key不能为空");
        }
        ScheduleTask<?,?> scheduleTask;
        if (task instanceof ScheduleTask<?,?>) {
            scheduleTask = ((ScheduleTask<?,?>) task);
        } else {
            scheduleTask = this.getScheduleTaskFactory().create(task);
        }
        String taskId = scheduleTask.getId();
        this.taskMap.put(taskId, scheduleTask);
        log.debug("定时任务开始执行调度：{}", task);
        scheduleTask.start();
        return scheduleTask;
    }

    @Override
    public ScheduleTask<?,?> schedule(Job<?> job, Trigger trigger, TaskParameters parameters) {
        return this.schedule(this.getScheduleTaskFactory().create(job, trigger, parameters));
    }

    @Override
    public void shutdown() {
        for (ScheduleTask<?,?> task : this.taskMap.values()) {
            task.cancel(true);
        }
        this.taskMap.clear();
    }

    @Override
    public void trigger(String taskId) {
        this.trigger(taskId, null);
    }

    @Override
    public void trigger(String taskId, TaskParameters params) {
        ScheduleTask<?,?> task = this.findById(taskId);
        if (task != null) {
            task.runOnce(task.buildContext(params));
        }
    }

    @Override
    public void pause(String taskId) {
        ScheduleTask<?,?> task = this.findById(taskId);
        if (task != null) {
            task.pause();
        }
    }

    @Override
    public void resume(String taskId) {
        ScheduleTask<?,?> task = this.findById(taskId);
        if (task != null) {
            task.resume();
        }
    }

    @Override
    public void remove(String taskId) {
        this.remove(taskId, false);
    }

    @Override
    public void remove(String taskId, boolean force) {
        ScheduleTask<?,?> task = this.findById(taskId);
        if (task != null) {
            task.cancel(force);
            this.taskMap.remove(taskId);
        }
    }

    @Override
    public void modify(TaskDescriptor td, TriggerDescriptor tgd, Map<String, Object> param) {
        ScheduleTask<?,?> task = this.findById(td.getId());
        if (task != null) {
            if (task.isPaused()) {
                this.modifyTask(task, tgd, param);
            } else {
                task.cancel(true);
                this.modifyTask(task, tgd, param);
                task.restart();
            }
        }
    }

    private void modifyTask(ScheduleTask<?,?> task, TriggerDescriptor tgd, Map<String, Object> param) {
        if (tgd != null) {
            Trigger newTrigger = tgd.toTrigger();
            task.resetTrigger(newTrigger);
        }
        if (param != null) {
            task.setParameters(new TaskParameters(param));
        }
    }

}
