package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.sched.trans.msg.TriggerOperationResult;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ExecutingTasks {

    private final Map<String, TriggerOperationResult> tasks = new ConcurrentHashMap<>();

    public void addTask(TriggerOperationResult tor) {
        this.tasks.put(tor.getExecutionId(), tor);
    }

    public void removeTask(String executionId) {
        this.tasks.remove(executionId);
    }

    public void removeTask(TriggerOperationResult tor) {
        this.removeTask(tor.getExecutionId());
    }

    public Map<String, TriggerOperationResult> getExistingTasks() {
        return tasks;
    }

    public void clear() {
        this.tasks.clear();
    }
}
