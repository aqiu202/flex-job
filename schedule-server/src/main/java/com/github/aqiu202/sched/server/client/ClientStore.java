package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;

import java.net.SocketAddress;
import java.util.List;

public interface ClientStore {

    RegisteredClientDescriptor addClient(ClientDescriptor client, SocketAddress remoteAddress);

    default void activeClient(String clientId) {
        RegisteredClientDescriptor client = this.findById(clientId);
        if (client != null) {
            client.setAvailable(true);
        }
    }

    List<RegisteredClientDescriptor> findByName(String name);

    RegisteredClientDescriptor findById(String clientId);

    List<RegisteredClientDescriptor> getAll();

    void removeClient(String clientId);

}
