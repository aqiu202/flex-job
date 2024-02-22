package com.github.aqiu202.sched.server.http.method;

import com.github.aqiu202.sched.core.util.ReflectionUtils;
import com.github.aqiu202.sched.server.http.ReadableHttpRequest;
import com.github.aqiu202.sched.server.http.path.HttpPath;

import java.lang.reflect.Method;

/**
 * 将Http的请求分发到由jax-ws注解标注的方法上
 */
public interface EndpointInvoker {

    MethodParameterResolver getParameterResolver();

    default Object invoke(HttpPath httpPath, ReadableHttpRequest request, Method method, Object instance) {
        Object[] args = this.getParameterResolver().resolveParameters(httpPath, request, method);
        return this.doInvoke(method, instance, args);
    }

    default Object doInvoke(Method method, Object instance, Object... args) {
        return ReflectionUtils.invokeMethod(method, instance, args);
    }
}
