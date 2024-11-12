package com.github.aqiu202.sched.server.data;

import com.github.aqiu202.sched.core.task.TaskDescriptor;

import java.time.LocalDateTime;

public class TaskRecord {

    public TaskRecord() {
    }

    public TaskRecord(TaskDescriptor task, int type, String result) {
        this.task = task;
        this.type = type;
        this.result = result;
        this.createdTime = LocalDateTime.now();
    }

    public TaskRecord(TaskDescriptor task, int type) {
        this(task, type, null);
    }

    public TaskRecord(TaskDescriptor task, RecordType type) {
        this(task, type, null);
    }

    public TaskRecord(TaskDescriptor task, RecordType type, String result) {
        this(task, type.getCode(), result);
    }

    private Long id;
    private TaskDescriptor task;
    private int type;
    private String clientId;
    private String clientName;
    private String clientAddr;
    private String result;
    private String description;
    private LocalDateTime createdTime;

    public TaskDescriptor getTask() {
        return task;
    }

    public void setTask(TaskDescriptor task) {
        this.task = task;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public String getClientAddr() {
        return clientAddr;
    }

    public void setClientAddr(String clientAddr) {
        this.clientAddr = clientAddr;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
}
