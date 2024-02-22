package com.github.aqiu202.sched.server.http.method;

import java.lang.reflect.Method;

public class AsmParameterNamesResolver implements ParameterNamesResolver {

    private final AsmParameterNamesReader reader = new AsmParameterNamesReader();

    @Override
    public String[] resolveParameterNames(Method method) {
        return this.reader.readParameterNames(method).toArray(new String[0]);
    }

}
