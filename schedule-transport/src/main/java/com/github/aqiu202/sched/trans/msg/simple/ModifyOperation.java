package com.github.aqiu202.sched.trans.msg.simple;


import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.OperationResult;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

public class ModifyOperation extends CommonOperation {

    private String clientName;

    private final Set<JobDescriptor> toAddedJobs = new LinkedHashSet<>();
    private final Set<JobDescriptor> toRemovedJobs = new LinkedHashSet<>();

    public void addNewJob(JobDescriptor job) {
        this.toAddedJobs.add(job);
    }

    public void addNewJobs(Collection<JobDescriptor> jobs) {
        this.toAddedJobs.addAll(jobs);
    }

    public void addRemoveJob(JobDescriptor job) {
        this.toRemovedJobs.add(job);
    }

    public void addRemoveJobs(Collection<JobDescriptor> jobs) {
        this.toRemovedJobs.addAll(jobs);
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public Set<JobDescriptor> getToAddedJobs() {
        return toAddedJobs;
    }

    public Set<JobDescriptor> getToRemovedJobs() {
        return toRemovedJobs;
    }

    @Override
    public OperationResult execute() {
        return new ModifyOperationResult().success();
    }

}
