package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;

import java.util.ArrayList;
import java.util.List;

public class InitializeTasksOperation implements MessageContent {

    public InitializeTasksOperation() {
    }

    private List<InitializeTask> initializeTasks;

    public void addInitializeTask(InitializeTask task) {
        if (this.initializeTasks == null) {
            this.initializeTasks = new ArrayList<>();
        }
        this.initializeTasks.add(task);
    }

    public List<InitializeTask> getInitializeTasks() {
        return initializeTasks;
    }

    public void setInitializeTasks(List<InitializeTask> initializeTasks) {
        this.initializeTasks = initializeTasks;
    }

}
