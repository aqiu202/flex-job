package com.github.aqiu202.sched.server.task;

import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.server.data.Pagination;
import com.github.aqiu202.sched.server.data.SimplePagination;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;

public class RAMTaskStore implements TaskStore {

    private final TaskChecker taskChecker = new TaskChecker();
    private final Map<String, TaskDescriptor> taskMap = new ConcurrentSkipListMap<>();

    @Override
    public void add(TaskDescriptor entity) {
        this.taskMap.put(entity.getId(), entity);
    }

    @Override
    public TaskDescriptor findById(String taskId) {
        return this.taskMap.get(taskId);
    }

    @Override
    public void remove(TaskDescriptor entity) {
        String taskId = entity.getId();
        TaskDescriptor task = this.findById(taskId);
        this.taskChecker.remove(task);
        this.taskMap.remove(taskId);
    }

    @Override
    public void inactive(TaskDescriptor entity) {
        this.remove(entity);
    }

    @Override
    public List<TaskDescriptor> getAll() {
        return new ArrayList<>(this.taskMap.values());
    }

    @Override
    public List<TaskDescriptor> search(int limit, Map<String, String> param) {
        List<TaskDescriptor> all = this.getAll();
        String name = param.get("name");
        if (StringUtils.isNotBlank(name)) {
            all = all.stream().filter(td -> {
                String taskName = td.getName();
                return StringUtils.isNotBlank(taskName) && taskName.contains(name);
            }).collect(Collectors.toList());
        }
        int size = all.size();
        if (size > limit) {
            all = all.subList(0, limit);
        }
        return all;
    }

    @Override
    public Pagination<TaskDescriptor> paging(int page, int size, Map<String, String> params) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 1;
        }
        String name = params.get("name");
        List<TaskDescriptor> all;
        if (StringUtils.isNotBlank(name)) {
            all = this.getAll()
                    .stream()
                    .filter(td -> td.getName().contains(name))
                    .collect(Collectors.toList());
        } else {
            all = this.getAll();
        }
        int start = (page - 1) * size;
        int end = page * size;
        end = Math.min(end, all.size());
        return new SimplePagination<>(all.subList(start, end), all.size());
    }

    @Override
    public List<TaskDescriptor> findByJobId(String jobId) {
        return this.taskMap.values()
                .stream()
                .filter(td -> StringUtils.equals(td.getJob().getId(), jobId))
                .collect(Collectors.toList());
    }

    @Override
    public void save(TaskDescriptor td) {
        String taskId = td.getId();
        if (StringUtils.isNotBlank(taskId)) {
            this.taskMap.put(taskId, td);
        }
    }

    @Override
    public boolean exists(TaskDescriptor key) {
        return !this.taskChecker.tryPut(key);
    }

    @Override
    public TaskDescriptor findByKey(TaskDescriptor key) {
        for (TaskDescriptor item : this.taskMap.values()) {
            if (Objects.equals(item, key)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public void inactiveAll() {

    }
}
