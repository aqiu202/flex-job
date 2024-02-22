package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.server.client.RegisteredScheduleJobClient;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class FairClientSelector implements ClientSelector {

    @Override
    public ScheduleJobClient select(List<ScheduleJobClient> clients, TaskContext taskContext) {
        List<RegisteredScheduleJobClient> registeredClients = clients.stream().map(client -> {
            if (client instanceof RegisteredScheduleJobClient) {
                return (RegisteredScheduleJobClient) client;
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        return this.selectFair(registeredClients);
    }

    protected ScheduleJobClient selectFair(List<RegisteredScheduleJobClient> clients) {
        if (clients.isEmpty()) {
            return null;
        }
        return clients.stream().min((a, b) -> Math.toIntExact(a.getLatency() - b.getLatency())).orElseGet(() -> clients.get(0));
    }
}
