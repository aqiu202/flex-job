package com.github.aqiu202.sched.server.data;

import java.net.SocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientNetworkRelation {
    private final Map<SocketAddress, String> resource = new ConcurrentHashMap<>();

    public void addClient(SocketAddress address, String clientName) {
        this.resource.put(address, clientName);
    }

    public void addClientIfAbsent(SocketAddress address, String clientName) {
        this.resource.putIfAbsent(address, clientName);
    }

    public boolean hasClient(SocketAddress address) {
        return this.resource.containsKey(address);
    }

    public String getClientName(SocketAddress address) {
        return this.resource.get(address);
    }

    public void removeClient(SocketAddress address) {
        this.resource.remove(address);
    }
}
