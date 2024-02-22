package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;

import java.security.SecureRandom;
import java.util.List;

public class WeightedRandomClientSelector implements ClientSelector {
    private final SecureRandom random = new SecureRandom();

    @Override
    public ScheduleJobClient select(List<ScheduleJobClient> clients, TaskContext taskContext) {
        WeightedDecisionMaker decisionMaker = new WeightedDecisionMaker(clients);
        int currentIndex = this.random.nextInt(decisionMaker.getTotal()) + 1;
        return clients.get(decisionMaker.getIndex(currentIndex));
    }

}
