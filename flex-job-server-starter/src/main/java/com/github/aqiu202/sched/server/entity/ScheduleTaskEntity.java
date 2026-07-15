package com.github.aqiu202.sched.server.entity;


import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;
import com.github.aqiu202.sched.server.jpa.JpaExecutor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Id;

@Entity
public class ScheduleTaskEntity {

    public ScheduleTaskEntity() {
    }

    public ScheduleTaskEntity(TaskDescriptor td) {
        this.id = td.getId();
        this.taskName = td.getName();
        this.param = td.getParam();
        this.pause = td.isPaused();
        this.valid = td.isValid();
        this.available = td.isAvailable();
        JobDescriptor jd = td.getJob();
        if (jd != null) {
            this.jobId = jd.getId();
        }
        TriggerDescriptor tgd = td.getTrigger();
        if (tgd != null) {
            this.zone = tgd.getZone();
            this.cron = tgd.getCron();
            this.immediately = tgd.isImmediately();
            this.initialDelay = tgd.getInitialDelay();
            this.fixedRate = tgd.getFixedRate();
            this.period = tgd.getPeriod();
        }
    }

    @Id
    @Column(length = 50)
    private String id;

    private String taskName;

    @Column(length = 50)
    private String jobId;

    @Column(length = 2048)
    private String param;

    @Column(length = 50)
    private String zone;

    private Boolean fixedRate;

    @Column(length = 16)
    private String cron;
    /**
     * 周期（单位：毫秒）
     */
    private long period;
    /**
     * 初始延迟（单位：毫秒）
     */
    private long initialDelay;
    /**
     * 是否立即执行
     */
    private boolean immediately;

    private boolean available;

    private boolean pause;

    private boolean valid = true;

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String name) {
        this.taskName = name;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getParam() {
        return param;
    }

    public void setParam(String param) {
        this.param = param;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public Boolean getFixedRate() {
        return fixedRate;
    }

    public void setFixedRate(Boolean fixedRate) {
        this.fixedRate = fixedRate;
    }

    public String getCron() {
        return cron;
    }

    public void setCron(String cron) {
        this.cron = cron;
    }

    public long getPeriod() {
        return period;
    }

    public void setPeriod(long period) {
        this.period = period;
    }

    public long getInitialDelay() {
        return initialDelay;
    }

    public void setInitialDelay(long initialDelay) {
        this.initialDelay = initialDelay;
    }

    public boolean isImmediately() {
        return immediately;
    }

    public void setImmediately(boolean immediately) {
        this.immediately = immediately;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public boolean isPause() {
        return pause;
    }

    public void setPause(boolean pause) {
        this.pause = pause;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public TaskDescriptor toTaskDescriptor(JpaExecutor jpaExecutor) {
        ScheduleJobEntity jobEntity = jpaExecutor.findOne(ScheduleJobEntity.class, this.jobId);
        JobDescriptor jd;
        if (jobEntity != null) {
            jd = jobEntity.toJobDescriptor();
        } else {
            jd = new JobDescriptor();
            jd.setId(this.jobId);
        }
        return buildTaskDescriptor(jd);
    }

    private TaskDescriptor buildTaskDescriptor(JobDescriptor jd) {
        TriggerDescriptor tgd = new TriggerDescriptor();
        tgd.setZone(this.zone);
        tgd.setCron(this.cron);
        tgd.setImmediately(this.immediately);
        tgd.setFixedRate(this.fixedRate);
        tgd.setInitialDelay(this.initialDelay);
        tgd.setPeriod(this.period);
        TaskDescriptor td = new TaskDescriptor(jd, tgd, this.param);
        td.setId(this.id);
        td.setName(this.taskName);
        td.setAvailable(this.available);
        td.setPaused(this.pause);
        td.setValid(this.valid);
        return td;
    }
}
