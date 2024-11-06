package com.github.aqiu202.sched.server.config;

import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.server.lb.ClientSelectors;

public enum ScheduleLoadBalanceStrategy {

    POLLING(ClientSelectors.POLLING),
    RANDOM(ClientSelectors.RANDOM),
    WEIGHTED(ClientSelectors.WEIGHTED),
    WEIGHTED_RANDOM(ClientSelectors.WEIGHTED_RANDOM),
    HASH(ClientSelectors.HASH),
    FAIR(ClientSelectors.FAIR),
    BROADCAST(ClientSelectors.BROADCAST),
    @Deprecated
    FIRST(ClientSelectors.TEST);
    private final ClientSelector clientSelector;

    ScheduleLoadBalanceStrategy(ClientSelector clientSelector) {
        this.clientSelector = clientSelector;
    }

    public ClientSelector getClientSelector() {
        return clientSelector;
    }
}
