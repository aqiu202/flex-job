package com.github.aqiu202.sched.client.reflect.invoke;

import com.github.aqiu202.sched.client.reflect.cache.ReflectCache;
import com.github.aqiu202.sched.client.reflect.exp.RuntimeInvokeException;
import com.github.aqiu202.sched.core.util.ReflectionUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class NativeMethodInvoker implements MethodInvoker, ReflectCache<Method> {

    private static final ConcurrentMap<String, Method> nativeMethodsCache = new ConcurrentHashMap<>();

    private final Method method;

    private Object target;

    public NativeMethodInvoker(Method method) {
        ReflectionUtils.makeAccessible(method);
        this.method = method;
    }

    public NativeMethodInvoker(Class<?> type, String methodName) {
        this(type, methodName, new Class[0]);
    }

    public NativeMethodInvoker(Class<?> type, String methodName, Class<?>... parameterTypes) {
        this.method = this.cache(ReflectionUtils.generateKey(type, methodName, parameterTypes), () -> {
            try {
                Method m = type.getDeclaredMethod(methodName, parameterTypes);
                ReflectionUtils.makeAccessible(m);
                return m;
            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        });
    }


    @Override
    public Object invoke(Object target, Object... args) {
        try {
            if (target == null) {
                if (this.target == null) {
                    this.target = this.method.getDeclaringClass().getConstructor().newInstance();
                }
                target = this.target;
            }
            return this.method.invoke(target, args);
        } catch (IllegalAccessException e) {
            throw new RuntimeInvokeException("通过反射调用方法异常", e);
        } catch (InstantiationException | NoSuchMethodException e) {
            throw new RuntimeInvokeException("利用反射通过构造器创建实例异常", e);
        } catch (InvocationTargetException e) {
            Throwable targetException = e.getTargetException();
            if (targetException instanceof RuntimeException) {
                throw (RuntimeException) targetException;
            }
            throw new RuntimeInvokeException("通过反射调用方法异常", e.getTargetException());
        }
    }

    @Override
    public ConcurrentMap<String, Method> getCache() {
        return nativeMethodsCache;
    }
}
