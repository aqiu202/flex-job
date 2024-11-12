package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;

import java.util.List;

public interface ClientJobStore {

    default void addClient(RegisteredClientDescriptor client) {
        String clientId = client.getId();
        List<JobDescriptor> jobs = client.getJobs();
        if (CollectionUtils.isNotEmpty(jobs)) {
            for (JobDescriptor jd : jobs) {
                this.addClientJob(clientId, jd.getId());
            }
        }
    }

    void addClientJob(String clientId, String jobId);

    void removeClient(String clientId);

    List<String> findClientIdsByJobId(String jobId);

}
