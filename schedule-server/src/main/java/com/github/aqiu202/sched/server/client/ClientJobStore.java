package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.client.ScheduleJobClient;
import com.github.aqiu202.sched.core.util.CollectionUtils;

import java.util.List;

public interface ClientJobStore {

    default void addClient(ScheduleJobClient client) {
        String clientName = client.getName();
        List<JobDescriptor> jobs = client.getJobs();
        if (CollectionUtils.isNotEmpty(jobs)) {
            for (JobDescriptor jd : jobs) {
                this.addClientJob(clientName, jd.getId());
            }
        }
    }

    void addClientJob(String clientName, String jobId);

    void removeClient(String clientName);

    List<String> findClientNamesByJobId(String jobId);

}
