package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class WeightedClientSelector implements ClientSelector {
    private final ConcurrentMap<String, Integer> map = new ConcurrentHashMap<>();

    @Override
    public RegisteredClientDescriptor selectOne(List<RegisteredClientDescriptor> clients, TaskContext taskContext) {
        WeightedDecisionMaker decisionMaker = new WeightedDecisionMaker(clients);
        int currentIndex = this.map.compute(taskContext.getTaskId(), (k, v) -> {
            if (Objects.isNull(v)) {
                v = 1;
            } else {
                v++;
            }
            if (v > decisionMaker.getTotal()) {
                v = 1;
            }
            return v;
        });
        return clients.get(decisionMaker.getIndex(currentIndex));
    }

}
