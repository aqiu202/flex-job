package com.github.aqiu202.sched.server.entity;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.key.JobKeyDescriptor;
import com.github.aqiu202.sched.core.util.JacksonUtils;
import com.github.aqiu202.sched.core.util.StringUtils;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.util.Properties;

@Entity
public class ScheduleJobEntity {

    public ScheduleJobEntity(JobDescriptor jd) {
        String jobId = jd.getId();
        if (StringUtils.isNotBlank(jobId)) {
            this.id = jobId;
        }
        this.type = jd.getType();
        this.jobName = jd.getKey().getName();
        this.jobGroup = jd.getKey().getGroup();
        this.description = jd.getDescription();
        this.available = jd.isAvailable();
        Properties otherProperties = jd.getOtherProperties();
        if (otherProperties != null) {
            this.property = JacksonUtils.toJson(otherProperties);
        }
    }

    public ScheduleJobEntity() {
    }

    @Id
    @Column(length = 50)
    private String id;

    private String jobName;

    private String jobGroup;

    private String type;

    private String description;

    @Column(length = 2048)
    private String property;

    private boolean available;

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String name) {
        this.jobName = name;
    }

    public String getJobGroup() {
        return jobGroup;
    }

    public void setJobGroup(String group) {
        this.jobGroup = group;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProperty() {
        return property;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public JobDescriptor toJobDescriptor() {
        JobDescriptor jd = new JobDescriptor(
                new JobKeyDescriptor().setGroup(this.jobGroup).setName(this.jobName),
                this.description
        );
        jd.setId(this.id);
        jd.setAvailable(this.available);
        jd.setType(this.type);
        if (StringUtils.isNotBlank(this.property)) {
            jd.setOtherProperties(JacksonUtils.toObject(this.property, Properties.class));
        }
        return jd;
    }
}
