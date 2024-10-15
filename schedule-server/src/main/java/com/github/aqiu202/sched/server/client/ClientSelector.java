package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;

import java.util.List;

/**
 * 客户端选择器（负载均衡决策者）
 */
@FunctionalInterface
public interface ClientSelector {

    /**
     * <b>从多个客户端中选择其中的某个客户端</b>
     *
     * @param clients     客户端列表
     * @param taskContext 本次任务触发的信息
     * @return {@link ClientDescriptor}
     * @author aqiu 2022/10/12 10:06
     **/
    ClientDescriptor select(List<ClientDescriptor> clients, TaskContext taskContext);

}
