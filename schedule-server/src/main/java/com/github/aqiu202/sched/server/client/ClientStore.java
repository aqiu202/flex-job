package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.trans.client.ClientDescriptor;

import java.util.List;

public interface ClientStore {

    void addClient(ClientDescriptor client);

    default void activeClient(String name) {
        this.getClient(name).setAvailable(true);
    }

    ClientDescriptor getClient(String name);

    List<ClientDescriptor> getAll();

    void removeClient(String clientName);

}
