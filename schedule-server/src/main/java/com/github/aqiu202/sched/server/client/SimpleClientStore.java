package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SimpleClientStore implements ClientStore {

    private final Map<String, ClientDescriptor> clientMap = new ConcurrentHashMap<>();

    @Override
    public void addClient(ClientDescriptor client) {
        String clientName = client.getName();
        if (clientMap.containsKey(clientName)) {
            throw new RuntimeException("该名称的客户端已经注册过了 - " + clientName);
        }
        clientMap.put(clientName, client);
    }

    @Override
    public ClientDescriptor getClient(String name) {
        return this.clientMap.get(name);
    }

    @Override
    public List<ClientDescriptor> getAll() {
        return new ArrayList<>(this.clientMap.values());
    }

    @Override
    public void removeClient(String clientName) {
        this.clientMap.remove(clientName);
    }
}
