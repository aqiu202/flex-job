package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;

import java.util.List;

public class HashClientSelector implements ClientSelector {

    @Override
    public ScheduleJobClient select(List<ScheduleJobClient> clients, TaskContext taskContext) {
        int size = clients.size();
        int index = Math.abs(taskContext.hashCode() % size);
        return clients.get(index);
    }
}
