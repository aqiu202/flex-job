package com.github.aqiu202.sched.server.jpa;


import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.server.data.Pagination;
import com.github.aqiu202.sched.server.data.SimplePagination;
import com.github.aqiu202.sched.server.entity.ScheduleTaskEntity;
import com.github.aqiu202.sched.server.entity.ScheduleTaskRecordEntity;
import com.github.aqiu202.sched.server.task.TaskStore;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JpaTaskStore implements TaskStore {

    private final JpaExecutor jpaExecutor;

    public JpaTaskStore(EntityManagerFactory emf) {
        this.jpaExecutor = new JpaExecutor(emf);
    }

    @Override
    public void add(TaskDescriptor entity) {
        this.jpaExecutor.persist(new ScheduleTaskEntity(entity));
    }

    @Override
    public TaskDescriptor findById(String taskId) {
        ScheduleTaskEntity taskEntity = this.jpaExecutor.findOne(ScheduleTaskEntity.class, taskId);
        if (taskEntity != null) {
            return taskEntity.toTaskDescriptor(this.jpaExecutor);
        }
        return null;
    }

    @Override
    public void inactive(TaskDescriptor td) {
        td.setAvailable(false);
        this.jpaExecutor.merge(new ScheduleTaskEntity(td));
    }

    @Override
    public void remove(TaskDescriptor td) {
        String taskId = td.getId();
        EntityManager entityManager = this.jpaExecutor.buildNewEntityManager();
        try {
            EntityTransaction transaction = entityManager.getTransaction();
            this.jpaExecutor.executeInTransaction(
                    transaction,
                    () -> {
                        this.jpaExecutor.forDelete(entityManager, ScheduleTaskRecordEntity.class)
                                .andEqual("task.id", taskId)
                                .execute();
                        ScheduleTaskEntity entity = entityManager.find(ScheduleTaskEntity.class, td.getId());
                        entityManager.remove(entity);
                    });
        } finally {
            entityManager.close();
        }
    }

    @Override
    public List<TaskDescriptor> getAll() {
        return this.jpaExecutor.forQuery(ScheduleTaskEntity.class).query()
                .stream()
                .map(e -> e.toTaskDescriptor(this.jpaExecutor))
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskDescriptor> search(int limit, Map<String, String> param) {
        JpaQuery<ScheduleTaskEntity> query = this.jpaExecutor.forQuery(ScheduleTaskEntity.class);

        String name = param.get("name");
        if (StringUtils.isNotBlank(name)) {
            query.andLike("taskName", "%" + name + "%");
        }
        return query.limitQuery(limit).stream()
                .map(e -> e.toTaskDescriptor(this.jpaExecutor)).collect(Collectors.toList());
    }

    @Override
    public Pagination<TaskDescriptor> paging(int page, int size, Map<String, String> params) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 1;
        }
        JpaQuery<ScheduleTaskEntity> query = jpaExecutor.forQuery(ScheduleTaskEntity.class);
        String name = params.get("name");
        if (StringUtils.isNotBlank(name)) {
            query.andLike("taskName", "%" + name + "%");
        }
        Pagination<ScheduleTaskEntity> pagination = query.pagingQuery((page - 1) * size, size);
        List<TaskDescriptor> rows = pagination.getRows()
                .stream()
                .map(e -> e.toTaskDescriptor(this.jpaExecutor))
                .collect(Collectors.toList());
        return new SimplePagination<>(rows, pagination.getTotal());
    }

    @Override
    public List<TaskDescriptor> findByJobId(String jobId) {
        return this.jpaExecutor.forQuery(ScheduleTaskEntity.class)
                .andEqual("jobId", jobId)
                .query().stream()
                .map(e -> e.toTaskDescriptor(this.jpaExecutor))
                .collect(Collectors.toList());
    }

    @Override
    public void save(TaskDescriptor td) {
        ScheduleTaskEntity entity = new ScheduleTaskEntity(td);
        this.jpaExecutor.merge(entity);
    }

    @Override
    public boolean exists(TaskDescriptor key) {
        JpaQuery<ScheduleTaskEntity> query = this.jpaExecutor.forQuery(ScheduleTaskEntity.class);
        String taskName = key.getName();
        if (StringUtils.isNotBlank(taskName)) {
            query.andEqual("taskName", taskName);
        }
        JobDescriptor job = key.getJob();
        if (job != null) {
            String jobId = job.getId();
            if (StringUtils.isNotBlank(jobId)) {
                query.andEqual("jobId", jobId);
            }
        }
        return !query.query().isEmpty();
    }

    @Override
    public TaskDescriptor findByKey(TaskDescriptor key) {
        JpaQuery<ScheduleTaskEntity> query = this.jpaExecutor.forQuery(ScheduleTaskEntity.class);
        String taskName = key.getName();
        if (StringUtils.isNotBlank(taskName)) {
            query.andEqual("taskName", taskName);
        }
        JobDescriptor job = key.getJob();
        if (job != null) {
            String jobId = job.getId();
            if (StringUtils.isNotBlank(jobId)) {
                query.andEqual("jobId", jobId);
            }
        }
        ScheduleTaskEntity taskEntity = query.queryOne();
        if (taskEntity != null) {
            return taskEntity.toTaskDescriptor(this.jpaExecutor);
        }
        return null;
    }

    @Override
    public void inactiveAll() {
        this.jpaExecutor.forUpdate(ScheduleTaskEntity.class)
                .set("available", false)
                .executeWithTransaction();
    }
}
