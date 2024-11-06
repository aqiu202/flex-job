package com.github.aqiu202.sched.server.client;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RAMClientJobStore implements ClientJobStore {

    private final Map<String, Set<String>> jobMap = new ConcurrentHashMap<>();

    @Override
    public void addClientJob(String clientId, String jobId) {
        this.jobMap.compute(jobId, (k, v) -> {
            if (Objects.isNull(v)) {
                v = new LinkedHashSet<>();
            }
            v.add(clientId);
            return v;
        });
    }

    @Override
    public void removeClient(String clientId) {
        for (Set<String> ids : this.jobMap.values()) {
            ids.remove(clientId);
        }
    }

    @Override
    public List<String> findClientIdsByJobId(String jobId) {
        return new ArrayList<>(this.jobMap.get(jobId));
    }

}
