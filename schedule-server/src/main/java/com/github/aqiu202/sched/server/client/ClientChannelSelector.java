package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.core.client.ScheduleJobClient;
import com.github.aqiu202.sched.core.util.CollectionUtils;

import java.util.List;

public interface ClientChannelSelector {

    default ClientChannelWrapper select(TaskContext taskContext) {
        ScheduleJobClient client = this.selectClient(taskContext);
        if (client == null) {
            throw new RuntimeException("未找到符合要求的任务客户端");
        }
        return new SimpleClientChannelWrapper(this.getClientManager().getClientChannel(client.getName()), client);
    }

    default ScheduleJobClient selectClient(TaskContext taskContext) {
        ClientSelector clientSelector = this.getClientSelector();
        ClientManager clientManager = this.getClientManager();
        List<ScheduleJobClient> clients = clientManager.findClientsByJobId(taskContext.getJob().getId());
        if (CollectionUtils.isEmpty(clients)) {
            throw new RuntimeException("找不到下发任务的客户端");
        }
        return clientSelector.select(clients, taskContext);
    }

    ClientSelector getClientSelector();

    ClientManager getClientManager();

}
