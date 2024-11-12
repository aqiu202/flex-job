package com.github.aqiu202.sched.server.task;

import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.server.data.StatefulDataStore;

import java.util.List;

public interface TaskStore extends StatefulDataStore<String, TaskDescriptor, TaskDescriptor> {

    List<TaskDescriptor> findByJobId(String jobId);

    void inactiveAll();
}
