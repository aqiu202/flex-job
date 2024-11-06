package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.flex.core.id.IdGenerator;
import com.github.aqiu202.flex.core.id.StringSnowFlakeIdGenerator;
import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;

import java.net.SocketAddress;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RAMClientStore implements ClientStore {

    private final Map<String, Map<String, RegisteredClientDescriptor>> clientMap = new ConcurrentHashMap<>();
    private final Map<String, RegisteredClientDescriptor> idMap = new ConcurrentHashMap<>();

    private final IdGenerator<String> idGenerator = new StringSnowFlakeIdGenerator();

    @Override
    public RegisteredClientDescriptor addClient(ClientDescriptor client, SocketAddress remoteAddress) {
        String clientName = client.getName();
        RegisteredClientDescriptor registeredClient = new RegisteredClientDescriptor(this.generateClientId(), client, remoteAddress);
        String clientId = registeredClient.getId();
        idMap.put(clientId, registeredClient);
        clientMap.compute(clientName, (k,v) -> {
            if (v == null) {
                v = new HashMap<>();
            }
            v.put(clientId, registeredClient);
            return v;
        });
        return registeredClient;
    }

    protected String generateClientId() {
        return this.idGenerator.nextId();
    }

    @Override
    public List<RegisteredClientDescriptor> findByName(String name) {
        Map<String, RegisteredClientDescriptor> nameMap = this.clientMap.get(name);
        if (CollectionUtils.isEmpty(nameMap)) {
            return Collections.emptyList();
        }
        return new ArrayList<>(nameMap.values());
    }

    @Override
    public RegisteredClientDescriptor findById(String clientId) {
        return this.idMap.get(clientId);
    }

    @Override
    public List<RegisteredClientDescriptor> getAll() {
        return new ArrayList<>(this.idMap.values());
    }

    @Override
    public void removeClient(String clientId) {
        RegisteredClientDescriptor client = this.idMap.remove(clientId);
        if (client != null) {
            String clientName = client.getName();
            Map<String, RegisteredClientDescriptor> cm = this.clientMap.get(clientName);
            if (cm != null) {
                cm.remove(clientId);
                if (cm.isEmpty()) {
                    this.clientMap.remove(clientName);
                }
            }
        }
    }
}
