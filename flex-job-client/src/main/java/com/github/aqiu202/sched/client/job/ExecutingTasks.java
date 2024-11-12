package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.sched.trans.msg.TriggerOperation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ExecutingTasks {

    private final Map<String, TriggerOperation> tasks = new ConcurrentHashMap<>();

    public void addTask(TriggerOperation tor) {
        this.tasks.put(tor.getExecutionId(), tor);
    }

    public void removeTask(String executionId) {
        this.tasks.remove(executionId);
    }

    public void removeTask(TriggerOperation tor) {
        this.removeTask(tor.getExecutionId());
    }

    public Map<String, TriggerOperation> getExistingTasks() {
        return tasks;
    }

    public void clear() {
        this.tasks.clear();
    }
}
