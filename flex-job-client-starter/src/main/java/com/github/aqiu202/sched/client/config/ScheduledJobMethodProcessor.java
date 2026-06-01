package com.github.aqiu202.sched.client.config;

import com.github.aqiu202.flex.core.scan.filter.MethodAnnotationFilter;
import com.github.aqiu202.sched.client.anno.ScheduledTarget;
import com.github.aqiu202.sched.client.anno.parser.AnnotationScheduledTaskParser;
import com.github.aqiu202.sched.client.anno.parser.SimpleAnnotationScheduledTaskParser;
import com.github.aqiu202.sched.client.scan.ScheduledMethodAnnotationsFilter;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.schedule.Task;
import org.springframework.aop.framework.autoproxy.AutoProxyUtils;
import org.springframework.aop.scope.ScopedObject;
import org.springframework.aop.scope.ScopedProxyUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ScheduledJobMethodProcessor implements BeanPostProcessor, BeanFactoryPostProcessor {

    private final Set<Class<?>> nonAnnotatedClasses = Collections.newSetFromMap(new ConcurrentHashMap<>(64));
    private ConfigurableListableBeanFactory beanFactory;
    private final MethodAnnotationFilter methodAnnotationFilter = ScheduledMethodAnnotationsFilter.instance;
    private final AnnotationScheduledTaskParser annotationScheduledTaskParser;

    public ScheduledJobMethodProcessor(AnnotationScheduledTaskParser annotationScheduledTaskParser) {
        this.annotationScheduledTaskParser = annotationScheduledTaskParser;
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (!ScopedProxyUtils.isScopedTarget(beanName)) {
            Class<?> type = null;
            try {
                type = AutoProxyUtils.determineTargetClass(beanFactory, beanName);
            } catch (Throwable ignored) {
            }
            if (type != null) {
                if (ScopedObject.class.isAssignableFrom(type)) {
                    try {
                        Class<?> targetClass = AutoProxyUtils.determineTargetClass(
                                beanFactory, ScopedProxyUtils.getTargetBeanName(beanName));
                        if (targetClass != null) {
                            type = targetClass;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                try {
                    processBean(type);
                } catch (Throwable ex) {
                    throw new BeanInitializationException("Failed to process @ScheduledJob " +
                            "annotation on bean with name '" + beanName + "'", ex);
                }
            }
        }
        return bean;
    }

    private void processBean(Class<?> type) {
        if (!this.nonAnnotatedClasses.contains(type) &&
                this.isScheduledTarget(type)) {
            if (!this.methodAnnotationFilter.matches(type)) {
                this.nonAnnotatedClasses.add(type);
            } else {
                List<Task<?,?>> parsedTasks = this.annotationScheduledTaskParser.parse(type);
                for (Task<?,?> parsedTask : parsedTasks) {
                    JobKey jobKey = parsedTask.getJob().getKey();
                    String jobName = jobKey.getName();
                    String jobGroup = jobKey.getGroup();
                    this.beanFactory.registerSingleton(String.format("%s-%sTask", jobGroup, jobName), parsedTask);
                }
            }
        }
    }

    private boolean isScheduledTarget(Class<?> type) {
        ScheduledTarget target = type.getAnnotation(ScheduledTarget.class);
        return target == null || target.enabled();
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }
}
