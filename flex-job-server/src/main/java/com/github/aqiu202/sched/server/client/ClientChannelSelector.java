package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;

import java.util.List;
import java.util.stream.Collectors;

public interface ClientChannelSelector {

    default List<ClientChannelWrapper> select(TaskContext taskContext) {
        List<RegisteredClientDescriptor> clients = this.selectClient(taskContext);
        if (CollectionUtils.isEmpty(clients)) {
            throw new RuntimeException("未找到符合要求的任务客户端");
        }
        return clients.stream()
                .map(client -> new SimpleClientChannelWrapper(this.getClientManager().getClientChannel(client.getId()), client))
                .collect(Collectors.toList());
    }

    default List<RegisteredClientDescriptor> selectClient(TaskContext taskContext) {
        ClientSelector clientSelector = this.getClientSelector();
        ClientManager clientManager = this.getClientManager();
        List<RegisteredClientDescriptor> clients = clientManager.findClientsByJobId(taskContext.getJob().getId());
        if (CollectionUtils.isEmpty(clients)) {
            throw new RuntimeException("找不到下发任务的客户端");
        }
        return clientSelector.select(clients, taskContext);
    }

    ClientSelector getClientSelector();

    ClientManager getClientManager();

}
