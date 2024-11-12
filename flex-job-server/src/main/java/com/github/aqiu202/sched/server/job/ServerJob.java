package com.github.aqiu202.sched.server.job;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.job.ServerTaskFunction;
import com.github.aqiu202.sched.core.job.SimpleJob;
import com.github.aqiu202.sched.core.key.JobKey;

public class ServerJob extends SimpleJob {

    private final JobDescriptor descriptor;

    public ServerJob(JobDescriptor job, ServerTaskFunction function) {
        super(JobKey.from(job.getKey()), function);
        this.descriptor = job;
    }

    public JobDescriptor getDescriptor() {
        return descriptor;
    }

    @Override
    public ServerTaskFunction getFunction() {
        return (ServerTaskFunction) super.getFunction();
    }
}
