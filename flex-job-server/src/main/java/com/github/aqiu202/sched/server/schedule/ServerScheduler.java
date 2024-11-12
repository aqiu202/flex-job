package com.github.aqiu202.sched.server.schedule;

import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskManager;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.server.job.ServerJob;

public interface ServerScheduler extends ScheduleTaskManager {

    default ScheduleTask<?,?> schedule(ServerJob serverJob, Trigger trigger) {
        return this.schedule(serverJob, trigger, true);
    }

    ScheduleTask<?,?> schedule(ServerJob serverJob, Trigger trigger, boolean autoStart);

    void start(String taskId);

}
