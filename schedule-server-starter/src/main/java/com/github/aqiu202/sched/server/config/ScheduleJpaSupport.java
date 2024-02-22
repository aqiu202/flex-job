package com.github.aqiu202.sched.server.config;


import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.entity.ScheduleTaskEntity;
import com.github.aqiu202.sched.server.job.JobStore;
import com.github.aqiu202.sched.server.jpa.JpaJobStore;
import com.github.aqiu202.sched.server.jpa.JpaTaskRecordStore;
import com.github.aqiu202.sched.server.jpa.JpaTaskStore;
import com.github.aqiu202.sched.server.task.TaskStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.PersistenceContext;
import javax.persistence.PersistenceUnit;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "schedule-server.enable-jpa", havingValue = "true")
@EntityScan(basePackageClasses = ScheduleTaskEntity.class)
public class ScheduleJpaSupport {

    private EntityManagerFactory entityManagerFactory;

    @PersistenceUnit
    public void setEntityManager(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Bean
    public JobStore jpaJobStore() {
        return new JpaJobStore(this.entityManagerFactory);
    }

    @Bean
    public TaskStore jpaTaskStore() {
        return new JpaTaskStore(this.entityManagerFactory);
    }

    @Bean
    public TaskRecordStore taskRecordStore() {
        return new JpaTaskRecordStore(this.entityManagerFactory);
    }
}
