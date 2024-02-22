package com.github.aqiu202.sched.server.job;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.key.JobKeyDescriptor;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.server.data.Pagination;
import com.github.aqiu202.sched.server.data.SimplePagination;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;

public class RAMJobStore implements JobStore {

    private static final Logger log = LoggerFactory.getLogger(RAMJobStore.class);

    private final Map<String, JobDescriptor> jobMap = new ConcurrentSkipListMap<>();
    private final JobChecker jobChecker = new JobChecker();
    private final Map<JobKeyDescriptor, JobDescriptor> keyJobMap = new HashMap<>();

    @Override
    public void add(JobDescriptor entity) {
        this.jobMap.put(entity.getId(), entity);
        this.keyJobMap.put(entity.getKey(), entity);
    }

    @Override
    public JobDescriptor findById(String jobId) {
        return this.jobMap.get(jobId);
    }

    @Override
    public void remove(JobDescriptor jd) {
        String jobId = jd.getId();
        this.jobMap.remove(jobId);
        JobKeyDescriptor jkd = jd.getKey();
        this.jobChecker.remove(jkd);
        this.keyJobMap.remove(jkd);
    }

    @Override
    public void inactive(JobDescriptor jd) {
        this.remove(jd);
        log.debug("内存存储模式下，不可以的Job[{}]已经被移除", jd);
    }

    @Override
    public List<JobDescriptor> getAll() {
        return new ArrayList<>(this.jobMap.values());
    }

    @Override
    public List<JobDescriptor> search(int limit, Map<String, String> param) {
        List<JobDescriptor> all = this.getAll();
        String description = param.get("description");
        if (StringUtils.isNotBlank(description)) {
            all = all.stream().filter(jd -> {
                String jobDescription = jd.getDescription();
                return StringUtils.isNotBlank(jobDescription) && jobDescription.contains(description);
            }).collect(Collectors.toList());
        }
        int size = all.size();
        if (size > limit) {
            all = all.subList(0, limit);
        }
        return all;
    }

    @Override
    public Pagination<JobDescriptor> paging(int page, int size, Map<String, String> params) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 1;
        }
        List<JobDescriptor> all = this.getAll();
        int start = (page - 1) * size;
        int end = page * size;
        end = Math.min(end, all.size());
        return new SimplePagination<>(all.subList(start, end), all.size());
    }

    @Override
    public void save(JobDescriptor td) {
        String jobId = td.getId();
        if (StringUtils.isNotBlank(jobId)) {
            this.jobMap.put(jobId, td);
            this.keyJobMap.put(td.getKey(), td);
        }
    }

    @Override
    public boolean exists(JobKeyDescriptor jkd) {
        return !this.jobChecker.tryPut(jkd);
    }

    @Override
    public JobDescriptor findByKey(JobKeyDescriptor jkd) {
        return this.keyJobMap.get(jkd);
    }

    @Override
    public void inactiveAll() {

    }
}
