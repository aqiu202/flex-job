package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.trans.client.ScheduleJobClient;

import java.util.List;

public interface ClientStore {

    void addClient(ScheduleJobClient client);

    default void activeClient(String name) {
        this.getClient(name).setAvailable(true);
    }

    ScheduleJobClient getClient(String name);

    List<ScheduleJobClient> getAll();

    void removeClient(String clientName);

}
