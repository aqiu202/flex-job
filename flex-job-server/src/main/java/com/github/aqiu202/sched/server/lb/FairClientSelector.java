package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;

import java.util.List;

public class FairClientSelector implements ClientSelector {

    @Override
    public RegisteredClientDescriptor selectOne(List<RegisteredClientDescriptor> clients, TaskContext taskContext) {
        return this.selectFair(clients);
    }

    protected RegisteredClientDescriptor selectFair(List<RegisteredClientDescriptor> clients) {
        if (clients.isEmpty()) {
            return null;
        }
        return clients.stream().min((a, b) -> Math.toIntExact(a.getLatency() - b.getLatency())).orElseGet(() -> clients.get(0));
    }
}
