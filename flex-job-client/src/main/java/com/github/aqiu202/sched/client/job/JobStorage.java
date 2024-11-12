package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.key.JobKey;

import java.util.*;

public class JobStorage {

    private final List<JobDescriptor> jobs = new ArrayList<>();
    private final List<Job<?>> jobList = new ArrayList<>();
    private final Map<String, Job<?>> jobIdMap = new HashMap<>();
    private final Map<JobKey, JobDescriptor> jobKeyMap = new HashMap<>();

    public void addJobs(Collection<Job<?>> jobs) {
        for (Job<?> job : jobs) {
            this.addJob(job);
        }
    }

    public JobDescriptor addJob(Job<?> job) {
        this.jobList.add(job);
        JobDescriptor descriptor = job.toDescriptor();
        this.jobKeyMap.put(job.getKey(), descriptor);
        this.jobs.add(descriptor);
        return descriptor;
    }

    public void clearJobs() {
        this.jobs.clear();
        this.jobList.clear();
    }

    public List<JobDescriptor> getJobs() {
        return this.jobs;
    }

    public void confirmJob(JobDescriptor jd) {
        for (Job<?> job : this.jobList) {
            if (job.matched(jd)) {
                String jobId = jd.getId();
                this.jobIdMap.put(jd.getId(), job);
                JobDescriptor ojd = this.jobKeyMap.get(job.getKey());
                if (ojd != null) {
                    ojd.setId(jobId);
                }
                break;
            }
        }
    }

    public Job<?> findJobById(String jobId) {
        return this.jobIdMap.get(jobId);
    }
}
