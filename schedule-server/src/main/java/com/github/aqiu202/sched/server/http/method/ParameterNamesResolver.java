package com.github.aqiu202.sched.server.http.method;

import java.lang.reflect.Method;

public interface ParameterNamesResolver {

    String[] resolveParameterNames(Method method);
}
