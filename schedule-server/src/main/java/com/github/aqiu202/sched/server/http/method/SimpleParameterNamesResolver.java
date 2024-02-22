package com.github.aqiu202.sched.server.http.method;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

public class SimpleParameterNamesResolver implements ParameterNamesResolver {

    @Override
    public String[] resolveParameterNames(Method method) {
        int parameterCount = method.getParameterCount();
        if (parameterCount == 0) {
            return new String[0];
        }
        Parameter[] parameters = method.getParameters();
        String[] methodNames = new String[parameterCount];
        for (int i = 0; i < parameterCount; i++) {
            Parameter parameter = parameters[i];
            methodNames[i] = parameter.getName();
        }
        return methodNames;
    }
}
