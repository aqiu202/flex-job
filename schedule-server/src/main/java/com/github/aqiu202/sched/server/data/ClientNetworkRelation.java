package com.github.aqiu202.sched.server.data;

import java.net.SocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientNetworkRelation {
    private final Map<SocketAddress, String> resource = new ConcurrentHashMap<>();

    public void addClient(SocketAddress address, String clientId) {
        this.resource.put(address, clientId);
    }

    public void addClientIfAbsent(SocketAddress address, String clientId) {
        this.resource.putIfAbsent(address, clientId);
    }

    public boolean hasClient(SocketAddress address) {
        return this.resource.containsKey(address);
    }

    public String getClientId(SocketAddress address) {
        return this.resource.get(address);
    }

    public void removeClient(SocketAddress address) {
        this.resource.remove(address);
    }
}
