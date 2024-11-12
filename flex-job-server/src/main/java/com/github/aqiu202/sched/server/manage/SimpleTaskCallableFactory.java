package com.github.aqiu202.sched.server.manage;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientChannelSelector;
import com.github.aqiu202.sched.core.job.ServerTaskFunction;
import com.github.aqiu202.sched.server.data.TaskRecordStore;

public class SimpleTaskCallableFactory implements TaskCallableFactory {

    private final TriggerMessageFactory messageFactory;
    private final ClientChannelSelector clientChannelSelector;
    private final TaskRecordStore taskRecordStore;

    public SimpleTaskCallableFactory(TriggerMessageFactory messageFactory,
                                     ClientChannelSelector clientChannelSelector,
                                     TaskRecordStore taskRecordStore) {
        this.messageFactory = messageFactory;
        this.clientChannelSelector = clientChannelSelector;
        this.taskRecordStore = taskRecordStore;
    }

    @Override
    public ClientChannelSelector getClientChannelSelector() {
        return clientChannelSelector;
    }

    @Override
    public TriggerMessageFactory getMessageFactory() {
        return messageFactory;
    }

    @Override
    public ServerTaskFunction createCallable(TaskContext taskContext) {
        return new SimpleTaskCallable(this.getMessageFactory(), this.getClientChannelSelector(), taskContext, this.taskRecordStore);
    }

}
