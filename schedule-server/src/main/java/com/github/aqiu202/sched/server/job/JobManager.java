package com.github.aqiu202.sched.server.job;

import com.github.aqiu202.flex.core.id.IdGenerator;
import com.github.aqiu202.flex.core.id.StringSnowFlakeIdGenerator;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.key.JobKeyDescriptor;
import com.github.aqiu202.flex.util.StringUtils;
import com.github.aqiu202.sched.server.data.KeyCounter;
import com.github.aqiu202.sched.server.data.Pagination;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class JobManager {

    private static final Logger log = LoggerFactory.getLogger(JobManager.class);
    private IdGenerator<String> idGenerator = new StringSnowFlakeIdGenerator();
    private final KeyCounter<String> jobKeyCounter = new KeyCounter<>();
    private final JobStore jobStore;

    public JobManager(JobStore jobStore) {
        this.jobStore = jobStore;
    }

    public JobManager() {
        this(new RAMJobStore());
    }

    public void setDefaultIdGenerator(IdGenerator<String> idGenerator) {
        this.idGenerator = idGenerator;
    }

    public JobStore getJobStore() {
        return jobStore;
    }

    public void add(JobDescriptor jd) {
        String jobId;
        JobKeyDescriptor jkd = jd.getKey();
        JobStore jobStore = this.getJobStore();
        if (jobStore.exists(jkd)) {
            jobId = jobStore.findByKey(jkd).getId();
            jd.setId(jobId);
        } else {
            jobId = this.createJobId();
            jd.setId(jobId);
            this.getJobStore().add(jd);
        }
        this.jobKeyCounter.add(jobId);
    }

    protected String createJobId() {
        return this.idGenerator.nextId();
    }

    public List<JobDescriptor> getAllJobs() {
        return this.getJobStore().getAll();
    }

    public List<JobDescriptor> search(int limit, Map<String, String> params) {
        return this.getJobStore().search(limit, params);
    }

    public Pagination<JobDescriptor> paging(int page, int size, Map<String, String> params) {
        return this.getJobStore().paging(page, size, params);
    }

    public JobDescriptor findById(String id) {
        return this.getJobStore().findById(id);
    }

    public boolean subtract(JobDescriptor jd) {
        boolean removed = this.jobKeyCounter.subtract(jd.getId());
        if (removed) {
            log.debug("Job计数器已经为零，Job[{}]正在标记为不可用状态", jd);
            this.getJobStore().inactive(jd);
        }
        return removed;
    }

    public void sync(JobDescriptor jd) {
        String jobId = jd.getId();
        if (StringUtils.isNotBlank(jobId)) {
            JobDescriptor job = this.findById(jobId);
            if (jd == job) {
                return;
            }
            job.merge(jd);
            this.getJobStore().save(job);
        }
    }

    public void activeJob(String jobId) {
        JobDescriptor jd = this.findById(jobId);
        this.activeJob(jd);
    }

    public void activeJob(JobDescriptor jd) {
        if (jd != null && !jd.isAvailable()) {
            log.debug("Job[{}]被标记为可用状态", jd);
            jd.setAvailable(true);
            this.sync(jd);
        }
    }

}
