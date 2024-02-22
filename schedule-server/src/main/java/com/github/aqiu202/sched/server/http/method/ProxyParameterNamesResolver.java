package com.github.aqiu202.sched.server.http.method;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

public class ProxyParameterNamesResolver implements ParameterNamesResolver {

    private final ParameterNamesResolver defaultResolver = new SimpleParameterNamesResolver();
    private final ParameterNamesResolver asmResolver = new AsmParameterNamesResolver();

    @Override
    public String[] resolveParameterNames(Method method) {
        Parameter[] parameters = method.getParameters();
        if (parameters.length == 0) {
            return new String[0];
        }
        Parameter parameter = parameters[0];
        ParameterNamesResolver resolver;
        if (parameter.isNamePresent()) {
            resolver = this.defaultResolver;
        } else {
            resolver = this.asmResolver;
        }
        return resolver.resolveParameterNames(method);
    }
}
