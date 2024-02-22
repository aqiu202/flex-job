package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;

import java.security.SecureRandom;
import java.util.List;

public class RandomClientSelector implements ClientSelector {
    private final SecureRandom random = new SecureRandom();

    @Override
    public ScheduleJobClient select(List<ScheduleJobClient> clients, TaskContext taskContext) {
        int size = clients.size();
        int index = random.nextInt(size);
        return clients.get(index);
    }
}
