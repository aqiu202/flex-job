package com.github.aqiu202.sched.server.jpa;

import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.server.data.Pagination;
import com.github.aqiu202.sched.server.data.SimplePagination;
import com.github.aqiu202.sched.server.data.TaskRecord;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.entity.ScheduleTaskRecordEntity;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JpaTaskRecordStore implements TaskRecordStore {

    private final JpaExecutor jpaExecutor;

    public JpaTaskRecordStore(EntityManagerFactory emf) {
        this.jpaExecutor = new JpaExecutor(emf);
    }

    @Override
    public void add(TaskRecord entity) {
        this.jpaExecutor.persist(new ScheduleTaskRecordEntity(entity));
    }

    @Override
    public TaskRecord findById(Long id) {
        ScheduleTaskRecordEntity entity = this.jpaExecutor.findOne(ScheduleTaskRecordEntity.class, id);
        if (entity != null) {
            return entity.toTaskRecord(this.jpaExecutor);
        }
        return null;
    }

    @Override
    public void remove(TaskRecord entity) {
        this.jpaExecutor.remove(entity);
    }

    @Override
    public List<TaskRecord> getAll() {
        return this.jpaExecutor.forQuery(ScheduleTaskRecordEntity.class)
                .query()
                .stream()
                .map(e -> e.toTaskRecord(this.jpaExecutor))
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskRecord> search(int limit, Map<String, String> param) {
        JpaQuery<ScheduleTaskRecordEntity> query = this.jpaExecutor.forQuery(ScheduleTaskRecordEntity.class);
        String searchKey = param.get("searchKey");
        if (StringUtils.isNotBlank(searchKey)) {
            String pattern = "%" + searchKey + "%";
            query.and(query.buildOrPredicate(
                    query.isLike("clientName", pattern),
                    query.isLike("description", pattern),
                    query.isLike("task.taskName", pattern)));
        }
        return query.limitQuery(limit)
                .stream()
                .map(e -> e.toTaskRecord(this.jpaExecutor)).collect(Collectors.toList());
    }

    @Override
    public Pagination<TaskRecord> paging(int page, int size, Map<String, String> params) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 1;
        }
        JpaQuery<ScheduleTaskRecordEntity> query = this.jpaExecutor.forQuery(ScheduleTaskRecordEntity.class);
        String taskId = params.get("taskId");
        if (StringUtils.isNotBlank(taskId)) {
            query.andEqual("task.id", taskId);
        }
        String taskName = params.get("taskName");
        if (StringUtils.isNotBlank(taskName)) {
            query.andLike("task.taskName", "%" + taskName + "%");
        }
        String type = params.get("type");
        if (StringUtils.isNotBlank(type)) {
            query.andEqual("type", Integer.parseInt(type));
        }
        String description = params.get("description");
        if (StringUtils.isNotBlank(description)) {
            query.andLike("description", "%" + description + "%");
        }
        String clientName = params.get("clientName");
        if (StringUtils.isNotBlank(clientName)) {
            query.andLike("clientName", "%" + clientName + "%");
        }
        String createdTime = params.get("createdTime");
        if (StringUtils.isNotBlank(createdTime)) {
            LocalDate date = LocalDate.parse(createdTime, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            LocalDateTime dateTime = LocalDateTime.of(date, LocalTime.MIN);
            query.and(query.buildAndPredicate(
                    query.isGreaterThanOrEqual("createdTime", dateTime),
                    query.isLessThan("createdTime", dateTime.plusDays(1))
            ));
        }
        Pagination<ScheduleTaskRecordEntity> pagination = query.pagingQuery((page - 1) * size, size);
        List<TaskRecord> rows = pagination.getRows()
                .stream()
                .map(e -> e.toTaskRecord(this.jpaExecutor))
                .collect(Collectors.toList());
        return new SimplePagination<>(rows, pagination.getTotal());
    }

    @Override
    public void save(TaskRecord entity) {
        this.jpaExecutor.merge(new ScheduleTaskRecordEntity(entity));
    }

    /**
     * 使用数据库持久化，支持查询
     */
    @Override
    public boolean supportQuery() {
        return true;
    }
}
