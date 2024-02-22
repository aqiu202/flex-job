package com.github.aqiu202.sched.server.ioc;

import com.github.aqiu202.sched.core.util.ClassUtils;

public class BeanWrapper {

    private final String beanName;
    private final Object bean;
    private final Class<?> beanType;
    private final Class<?>[] types;

    public BeanWrapper(Object bean) {
        this(ClassUtils.beanName(bean.getClass()), bean);
    }

    public BeanWrapper(String beanName, Object bean) {
        this.beanName = beanName;
        this.bean = bean;
        Class<?> beanType = bean.getClass();
        this.beanType = beanType;
        this.types = ClassUtils.resolveSupperClass(beanType).toArray(new Class<?>[0]);
    }

    public String getBeanName() {
        return beanName;
    }

    public Class<?> getBeanType() {
        return beanType;
    }

    public Object getBean() {
        return bean;
    }

    public Class<?>[] getTypes() {
        return types;
    }
}
