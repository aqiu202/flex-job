package com.github.aqiu202.sched.server.entity;

import com.github.aqiu202.sched.server.data.TaskRecord;
import com.github.aqiu202.sched.server.jpa.JpaExecutor;

import jakarta.persistence.*;

@Entity
public class ScheduleTaskRecordEntity extends BaseEntity {

    public ScheduleTaskRecordEntity() {
    }

    public ScheduleTaskRecordEntity(TaskRecord tr) {
        this.id = tr.getId();
        this.type = tr.getType();
        this.clientId = tr.getClientId();
        this.clientAddr = tr.getClientAddr();
        this.clientName = tr.getClientName();
        this.description = tr.getDescription();
        this.result = tr.getResult();
        this.task = new ScheduleTaskEntity(tr.getTask());
        this.createdTime = tr.getCreatedTime();
    }

    @ManyToOne
    @JoinColumn(name = "TASK_ID")
    private ScheduleTaskEntity task;
    private String clientId;
    private String clientName;
    private String clientAddr;
    private Integer type;
    @Lob
    private String result;
    @Column(length = 1024)
    private String description;

    public ScheduleTaskEntity getTask() {
        return task;
    }

    public void setTask(ScheduleTaskEntity task) {
        this.task = task;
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

    public int getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String jsonResult) {
        this.result = jsonResult;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskRecord toTaskRecord(JpaExecutor jpaExecutor) {
        TaskRecord taskRecord = new TaskRecord();
        taskRecord.setId(getId());
        taskRecord.setType(type);
        taskRecord.setClientAddr(clientAddr);
        taskRecord.setClientName(clientName);
        taskRecord.setDescription(description);
        taskRecord.setResult(result);
        taskRecord.setTask(task.toTaskDescriptor(jpaExecutor));
        taskRecord.setCreatedTime(getCreatedTime());
        return taskRecord;
    }
}
