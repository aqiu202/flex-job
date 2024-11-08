package com.github.aqiu202.sched.core.schedule;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;

import java.util.Map;

public interface ScheduleTaskManager {

    Map<String, ScheduleTask<?,?>> findAllTask();

    ScheduleTask<?,?> findById(String taskId);

    ScheduleTaskFactory getScheduleTaskFactory();

    ScheduleTask<?,?> schedule(Task<?,?> task);

    default ScheduleTask<?,?> schedule(Job<?> job, Trigger trigger) {
        return this.schedule(job, trigger, null);
    }

    ScheduleTask<?,?> schedule(Job<?> job, Trigger trigger, TaskParameters parameters);

    void trigger(String taskId);

    void trigger(String taskId, TaskParameters params);

    void pause(String taskId);

    void resume(String taskId);

//    void cancel(String taskId, boolean force);

    void remove(String taskId);

    void remove(String taskId, boolean force);

//    default void cancel(String taskId) {
//        this.cancel(taskId, false);
//    }

    default void modify(TaskDescriptor td, TriggerDescriptor tgd) {
        this.modify(td, tgd, null);
    }

    void modify(TaskDescriptor td, TriggerDescriptor tgd, Map<String, Object> param);

    void shutdown();
}
