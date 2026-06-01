package com.github.aqiu202.sched.client.parser;

import com.github.aqiu202.flex.util.reflect.invoke.MethodInvoker;
import com.github.aqiu202.flex.util.reflect.invoke.NativeMethodInvoker;
import com.github.aqiu202.sched.client.job.MethodInvokerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.lang.reflect.Method;

public class SpringMethodInvokerFactory implements MethodInvokerFactory, ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Override
    public MethodInvoker createMethodInvoker(Method method) {
        Class<?> declaringClass = method.getDeclaringClass();
        Object bean = this.applicationContext.getBean(declaringClass);
        return new NativeMethodInvoker(method, bean);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

}
