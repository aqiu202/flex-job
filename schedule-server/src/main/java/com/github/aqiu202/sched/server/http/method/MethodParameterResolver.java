package com.github.aqiu202.sched.server.http.method;

import com.github.aqiu202.sched.server.http.ReadableHttpRequest;
import com.github.aqiu202.sched.server.http.path.HttpPath;

import java.lang.reflect.Method;

/**
 * 根据jax-ws的注解将Http的请求信息注入到方法的参数上
 */
public interface MethodParameterResolver {

    Object[] resolveParameters(HttpPath httpPath, ReadableHttpRequest request, Method method);
}
