package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;

import java.util.List;

public class BroadcastClientSelector implements ClientSelector {
    @Override
    public RegisteredClientDescriptor selectOne(List<RegisteredClientDescriptor> clients, TaskContext taskContext) {
        List<RegisteredClientDescriptor> clientDescriptors = this.select(clients, taskContext);
        if (clientDescriptors.isEmpty()) {
            return null;
        }
        return clientDescriptors.get(0);
    }

    @Override
    public List<RegisteredClientDescriptor> select(List<RegisteredClientDescriptor> clients, TaskContext taskContext) {
        return clients;
    }
}
