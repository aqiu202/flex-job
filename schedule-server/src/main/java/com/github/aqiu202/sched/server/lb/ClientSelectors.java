package com.github.aqiu202.sched.server.lb;

import com.github.aqiu202.sched.server.client.ClientSelector;

/**
 * 定义了所有内置负载均衡策略
 */
public abstract class ClientSelectors {

    /**
     * 随机
     */
    public static final ClientSelector RANDOM = new RandomClientSelector();
    /**
     * 轮询（根据客户端注册顺序）--默认策略
     */
    public static final ClientSelector POLLING = new PollingClientSelector();
    /**
     * 根据客户端权重轮询
     */
    public static final ClientSelector WEIGHTED = new WeightedClientSelector();
    /**
     * 根据客户端权重随机
     */
    public static final ClientSelector WEIGHTED_RANDOM = new WeightedRandomClientSelector();
    /**
     * 哈希一致
     */
    public static final ClientSelector HASH = new HashClientSelector();
    /**
     * 根据延迟，选择延迟低的客户端下发任务
     */
    public static final ClientSelector FAIR = new FairClientSelector();

    /**
     * 只选取注册的第一个客户端，仅用作测试使用，不建议生产环境使用
     */
    @Deprecated
    public static final ClientSelector TEST = new TestClientSelector();

    /**
     * 广播
     */
    public static final BroadcastClientSelector BROADCAST = new BroadcastClientSelector();
}
