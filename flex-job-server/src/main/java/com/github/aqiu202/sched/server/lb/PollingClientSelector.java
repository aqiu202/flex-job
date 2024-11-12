package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class PollingClientSelector implements ClientSelector {

    private final ConcurrentMap<String, Integer> map = new ConcurrentHashMap<>();

    @Override
    public RegisteredClientDescriptor selectOne(List<RegisteredClientDescriptor> clients, TaskContext taskContext) {
        int size = clients.size();
        // 基于任务的轮询（不是Job）
        int index = this.map.compute(taskContext.getTaskId(), (k, v) -> {
            if (Objects.isNull(v)) {
                v = 0;
            } else {
                v++;
            }
            if (v >= size) {
                v %= size;
            }
            return v;
        });
        return clients.get(index);
    }

}
