package com.github.aqiu202.sched.server.task;

import com.github.aqiu202.flex.core.id.IdGenerator;
import com.github.aqiu202.flex.core.id.StringSnowFlakeIdGenerator;
import com.github.aqiu202.flex.util.StringUtils;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.server.data.Pagination;

import java.util.List;
import java.util.Map;

public class TaskManager {

    private IdGenerator<String> idGenerator = new StringSnowFlakeIdGenerator();

    public TaskManager(TaskStore taskStore) {
        this.taskStore = taskStore;
    }

    public TaskManager() {
        this(new RAMTaskStore());
    }

    private final TaskStore taskStore;
    public void setDefaultIdGenerator(IdGenerator<String> idGenerator) {
        this.idGenerator = idGenerator;
    }

    public TaskStore getTaskStore() {
        return taskStore;
    }

    /**
     * 添加客户端初始化任务
     *
     * @param td 任务信息
     * @return 是否添加成功
     */
    public boolean addInitializeTask(TaskDescriptor td) {
        boolean exists;
        String taskId;
        TaskStore taskStore = this.getTaskStore();
        if (!(exists = taskStore.exists(td))) {
            taskId = this.createTaskId();
            td.setId(taskId);
            // 初始化的任务默认名称为ID
            td.setName(taskId);
            this.getTaskStore().add(td);
        } else {
            taskId = taskStore.findByKey(td).getId();
            td.setId(taskId);
        }
        return !exists;
    }

    protected String createTaskId() {
        return this.idGenerator.nextId();
    }

    public void add(TaskDescriptor td) {
        String taskId = this.createTaskId();
        td.setId(taskId);
        this.getTaskStore().add(td);
    }

    public List<TaskDescriptor> getAllTasks() {
        return this.getTaskStore().getAll();
    }

    public Pagination<TaskDescriptor> paging(int page, int size, Map<String, String> params) {
        return this.getTaskStore().paging(page, size, params);
    }

    public void inactiveAllTasks() {
        this.getTaskStore().inactiveAll();
    }

    public TaskDescriptor findById(String id) {
        return this.getTaskStore().findById(id);
    }

    public List<TaskDescriptor> findByJobId(String jobId) {
        return this.getTaskStore().findByJobId(jobId);
    }

    public void inactive(String taskId) {
        this.getTaskStore().inactiveById(taskId);
    }

    public void remove(String taskId) {
        this.getTaskStore().removeById(taskId);
    }

    public void sync(TaskDescriptor td) {
        String taskId = td.getId();
        if (StringUtils.isNotBlank(taskId)) {
            TaskDescriptor task = this.findById(taskId);
            if (td == task) {
                return;
            }
            task.merge(td);
            this.getTaskStore().save(task);
        }
    }

    public void activeTask(String taskId) {
        TaskDescriptor td = this.findById(taskId);
        this.activeTask(td);
    }

    public void activeTask(TaskDescriptor td) {
        if (td != null && !td.isAvailable()) {
            td.setAvailable(true);
            this.sync(td);
        }
    }

}
