package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.flex.util.reflect.invoke.MethodInvoker;

import java.lang.reflect.Method;

public interface MethodInvokerFactory {

    MethodInvoker createMethodInvoker(Method method);
}
