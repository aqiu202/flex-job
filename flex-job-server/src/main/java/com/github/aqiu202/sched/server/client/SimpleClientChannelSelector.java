package com.github.aqiu202.sched.server.client;

public class SimpleClientChannelSelector implements ClientChannelSelector {

    private final ClientManager clientManager;
    private final ClientSelector clientSelector;

    public SimpleClientChannelSelector(ClientManager clientManager, ClientSelector clientSelector) {
        this.clientManager = clientManager;
        this.clientSelector = clientSelector;
    }

    @Override
    public ClientManager getClientManager() {
        return this.clientManager;
    }

    @Override
    public ClientSelector getClientSelector() {
        return clientSelector;
    }

}
