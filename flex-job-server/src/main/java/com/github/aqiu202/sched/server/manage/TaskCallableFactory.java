package com.github.aqiu202.sched.server.manage;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientChannelSelector;
import com.github.aqiu202.sched.core.job.ServerTaskFunction;

public interface TaskCallableFactory {

    ClientChannelSelector getClientChannelSelector();

    TriggerMessageFactory getMessageFactory();

    ServerTaskFunction createCallable(TaskContext taskContext);
}
