package com.github.aqiu202.sched.server.client;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SimpleClientJobStore implements ClientJobStore {

    private final Map<String, Set<String>> jobMap = new ConcurrentHashMap<>();

    @Override
    public void addClientJob(String clientName, String jobId) {
        this.jobMap.compute(jobId, (k, v) -> {
            if (Objects.isNull(v)) {
                v = new LinkedHashSet<>();
            }
            v.add(clientName);
            return v;
        });
    }

    @Override
    public void removeClient(String clientName) {
        for (Set<String> names : this.jobMap.values()) {
            names.remove(clientName);
        }
    }

    @Override
    public List<String> findClientNamesByJobId(String jobId) {
        return new ArrayList<>(this.jobMap.get(jobId));
    }

}
