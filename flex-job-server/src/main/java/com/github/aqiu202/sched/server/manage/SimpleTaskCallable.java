package com.github.aqiu202.sched.server.manage;

import com.github.aqiu202.sched.core.runtime.Partition;
import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.server.client.ClientChannelSelector;
import com.github.aqiu202.sched.server.client.ClientChannelWrapper;
import com.github.aqiu202.sched.core.job.ServerTaskFunction;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;
import com.github.aqiu202.sched.server.data.RecordType;
import com.github.aqiu202.sched.server.data.TaskRecord;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.trans.msg.TriggerOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务端下派任务的Callable，基于TCP（默认）
 */
public class SimpleTaskCallable implements ServerTaskFunction {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final ClientChannelSelector clientChannelSelector;
    private final TriggerMessageFactory messageFactory;
    private final TaskContext taskContext;
    private final TaskRecordStore taskRecordStore;

    public SimpleTaskCallable(TriggerMessageFactory messageFactory,
                              ClientChannelSelector clientChannelSelector,
                              TaskContext taskContext,
                              TaskRecordStore taskRecordStore) {
        this.taskContext = taskContext;
        this.clientChannelSelector = clientChannelSelector;
        this.messageFactory = messageFactory;
        this.taskRecordStore = taskRecordStore;
    }

    public ClientChannelSelector getClientChannelSelector() {
        return clientChannelSelector;
    }

    public TriggerMessageFactory getMessageFactory() {
        return messageFactory;
    }

    @Override
    public TaskContext getTaskContext() {
        return this.taskContext;
    }

    @Override
    public Object apply(ExecutionContext executionContext) {
        TaskContext taskContext = this.getTaskContext();
        log.info("开始派发事件：{}", taskContext);

        List<ClientChannelWrapper> channelWrappers = this.getClientChannelSelector().select(taskContext);
        int total = channelWrappers.size();
        if (total == 1) {
            TriggerOperation triggerMessage = this.getMessageFactory().createMessage(executionContext,
                    executionContext.getParameters());
            this.dispatchTriggerMessage(channelWrappers.get(0), triggerMessage);
        } else if (total > 1) {
            for (int i = 0; i < total; i++) {
                ExecutionContext ectx = executionContext.withPartition(new Partition(i + 1, total));
                TriggerOperation triggerMessage = this.getMessageFactory().createMessage(ectx,
                        ectx.getParameters());
                ClientChannelWrapper channelWrapper = channelWrappers.get(i);
                this.dispatchTriggerMessage(channelWrapper, triggerMessage);
            }
        }
        return null;
    }

    protected void dispatchTriggerMessage(ClientChannelWrapper channelWrapper, TriggerOperation triggerMessage) {
        if (this.taskRecordStore != null) {
            RegisteredClientDescriptor client = channelWrapper.getClient();
            TaskRecord tr = new TaskRecord();
            // 任务执行记录时间设置为任务的计划执行时间，防止记录时间有误差导致误解
            LocalDateTime dateTime = triggerMessage.getExecuteTime().toLocalDateTime();
            tr.setCreatedTime(dateTime);
            if (client != null) {
                tr.setClientName(client.getName());
                tr.setClientId(client.getId());
                tr.setClientAddr(client.getAddress());
            }
            String taskId = taskContext.getTaskId();
            TaskDescriptor td = new TaskDescriptor();
            td.setId(taskId);
            tr.setTask(td);
            tr.setType(RecordType.TASK_EXECUTION.getCode());
            this.taskRecordStore.add(tr);
        }
        channelWrapper.getChannel().writeAndFlush(triggerMessage);
    }

}
