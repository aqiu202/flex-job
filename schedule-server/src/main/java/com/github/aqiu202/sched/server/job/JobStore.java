package com.github.aqiu202.sched.server.job;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.key.JobKeyDescriptor;
import com.github.aqiu202.sched.server.data.StatefulDataStore;

public interface JobStore extends StatefulDataStore<String, JobKeyDescriptor, JobDescriptor> {

    void inactiveAll();
}
