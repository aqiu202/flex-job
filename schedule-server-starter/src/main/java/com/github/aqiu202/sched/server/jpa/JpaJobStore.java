package com.github.aqiu202.sched.server.jpa;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.key.JobKeyDescriptor;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.server.data.Pagination;
import com.github.aqiu202.sched.server.data.SimplePagination;
import com.github.aqiu202.sched.server.entity.ScheduleJobEntity;
import com.github.aqiu202.sched.server.job.JobStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JpaJobStore implements JobStore {

    private static final Logger log = LoggerFactory.getLogger(JpaJobStore.class);

    private final JpaExecutor jpaExecutor;

    public JpaJobStore(EntityManagerFactory emf) {
        this.jpaExecutor = new JpaExecutor(emf);
    }

    @Override
    public void add(JobDescriptor entity) {
        this.jpaExecutor.persist(new ScheduleJobEntity(entity));
    }

    @Override
    public JobDescriptor findById(String jobId) {
        ScheduleJobEntity jobEntity = this.jpaExecutor.findOne(ScheduleJobEntity.class, jobId);
        if (jobEntity != null) {
            return jobEntity.toJobDescriptor();
        }
        return null;
    }

    @Override
    public void remove(JobDescriptor jd) {
        this.jpaExecutor.remove(new ScheduleJobEntity(jd));
    }

    @Override
    public void inactive(JobDescriptor jd) {
        jd.setAvailable(false);
        this.jpaExecutor.merge(new ScheduleJobEntity(jd));
        log.debug("Job[{}]已经标记为不可用状态", jd);
    }

    @Override
    public List<JobDescriptor> getAll() {
        return this.jpaExecutor.forQuery(ScheduleJobEntity.class)
                .query()
                .stream()
                .map(ScheduleJobEntity::toJobDescriptor)
                .collect(Collectors.toList());
    }

    @Override
    public List<JobDescriptor> search(int limit, Map<String, String> param) {
        JpaQuery<ScheduleJobEntity> query = this.jpaExecutor.forQuery(ScheduleJobEntity.class);
        String searchKey = param.get("searchKey");
        if (StringUtils.isNotBlank(searchKey)) {
            String pattern = "%" + searchKey + "%";
            query.and(query.buildOrPredicate(
                    query.isLike("jobName", pattern),
                    query.isLike("description", pattern)
            ));
        }
        return query.limitQuery(limit)
                .stream()
                .map(ScheduleJobEntity::toJobDescriptor).collect(Collectors.toList());
    }

    @Override
    public Pagination<JobDescriptor> paging(int page, int size, Map<String, String> params) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 1;
        }
        Pagination<ScheduleJobEntity> pagination = this.jpaExecutor.forQuery(ScheduleJobEntity.class).pagingQuery((page - 1) * size, size);
        List<JobDescriptor> rows = pagination.getRows()
                .stream()
                .map(ScheduleJobEntity::toJobDescriptor)
                .collect(Collectors.toList());
        return new SimplePagination<>(rows, pagination.getTotal());
    }

    @Override
    public void save(JobDescriptor td) {
        this.jpaExecutor.merge(new ScheduleJobEntity(td));
    }

    @Override
    public boolean exists(JobKeyDescriptor key) {
        return !this.jpaExecutor.forQuery(ScheduleJobEntity.class)
                .andEqual("jobName", key.getName())
                .andEqual("jobGroup", key.getGroup()).query().isEmpty();
    }

    @Override
    public JobDescriptor findByKey(JobKeyDescriptor key) {
        ScheduleJobEntity jobEntity = this.jpaExecutor.forQuery(ScheduleJobEntity.class)
                .andEqual("jobName", key.getName())
                .andEqual("jobGroup", key.getGroup())
                .queryOne();
        if (jobEntity != null) {
            return jobEntity.toJobDescriptor();
        }
        return null;
    }

    @Override
    public void inactiveAll() {
        this.jpaExecutor.forUpdate(ScheduleJobEntity.class)
                .set("available", false)
                .executeWithTransaction();
    }
}
