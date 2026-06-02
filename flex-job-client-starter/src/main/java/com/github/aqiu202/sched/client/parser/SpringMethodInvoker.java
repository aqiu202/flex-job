package com.github.aqiu202.sched.client.parser;

import com.github.aqiu202.flex.util.reflect.exp.RuntimeInvokeException;
import com.github.aqiu202.flex.util.reflect.invoke.NativeMethodInvoker;
import org.springframework.beans.factory.ObjectProvider;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class SpringMethodInvoker extends NativeMethodInvoker {

    private final ObjectProvider<?> provider;

    public SpringMethodInvoker(Method method, ObjectProvider<?> provider) {
        super(method);
        this.provider = provider;
    }

    @Override
    public Object invoke(Object target, Object... args) {
        try {
            if (target == null) {
                target = this.provider.getIfAvailable();
            }
            return this.method.invoke(target, args);
        } catch (IllegalAccessException e) {
            throw new RuntimeInvokeException("通过反射调用方法异常", e);
        } catch (InvocationTargetException e) {
            Throwable targetException = e.getTargetException();
            if (targetException instanceof RuntimeException) {
                throw (RuntimeException) targetException;
            }
            throw new RuntimeInvokeException("通过反射调用方法异常", e.getTargetException());
        }
    }
}
