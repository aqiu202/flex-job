package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.flex.util.reflect.invoke.MethodInvoker;
import com.github.aqiu202.flex.util.reflect.invoke.NativeMethodInvoker;

import java.lang.reflect.Method;

public class SimpleMethodInvokerFactory implements MethodInvokerFactory {

    public static final SimpleMethodInvokerFactory INSTANCE = new SimpleMethodInvokerFactory();

    @Override
    public MethodInvoker createMethodInvoker(Method method) {
        return new NativeMethodInvoker(method);
    }
}
