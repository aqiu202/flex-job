package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.key.JobKeyDescriptor;
import com.github.aqiu202.sched.core.safe.SafeResource;
import com.github.aqiu202.sched.util.StringUtils;

import java.util.Objects;
import java.util.Properties;

public class JobDescriptor implements SafeResource, Cloneable {
    private String id;
    private JobKeyDescriptor key;
    private String description;
    private String type;
    private Properties otherProperties;

    private boolean available = false;

    public JobDescriptor() {
    }

    public JobDescriptor(Job<?> job) {
        this(job.getKey().toKeyDescriptor(), job.getDescription());
    }

    public JobDescriptor(JobKeyDescriptor key, String description) {
        this.key = key;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setKey(JobKeyDescriptor key) {
        this.key = key;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public JobKeyDescriptor getKey() {
        return key;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Properties getOtherProperties() {
        return otherProperties;
    }

    public void setOtherProperties(Properties otherProperties) {
        this.otherProperties = otherProperties;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void addProperty(String key, String value) {
        if (this.otherProperties == null) {
            this.otherProperties = new Properties();
        }
        this.otherProperties.setProperty(key, value);
    }

    public String findOtherProperty(String key) {
        if (this.otherProperties != null) {
            return this.otherProperties.getProperty(key);
        }
        return null;
    }

    public String findOtherProperty(String key, String defaultValue) {
        if (this.otherProperties != null) {
            return this.otherProperties.getProperty(key, defaultValue);
        }
        return defaultValue;
    }

    public void merge(JobDescriptor target) {
        if (StringUtils.isNotBlank(target.type)) {
            this.type = target.type;
        }
        if (StringUtils.isNotBlank(target.description)) {
            this.description = target.description;
        }
        if (target.key != null) {
            this.key = target.key;
        }
        if (target.otherProperties != null) {
            this.otherProperties = target.otherProperties;
        }
        this.available = target.available;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JobDescriptor that = (JobDescriptor) o;
        return Objects.equals(key, that.key);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key);
    }

    @Override
    public String toString() {
        return "JobDescriptor{" +
                "keyDescriptor=" + key +
                ", description='" + description + '\'' +
                '}';
    }

    @Override
    public JobDescriptor clone() {
        try {
            JobDescriptor clone = (JobDescriptor) super.clone();
            clone.setKey(this.getKey().clone());
            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

}
