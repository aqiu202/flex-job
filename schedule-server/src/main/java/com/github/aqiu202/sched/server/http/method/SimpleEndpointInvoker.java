package com.github.aqiu202.sched.server.http.method;

public class SimpleEndpointInvoker implements EndpointInvoker {

    private final MethodParameterResolver methodParameterResolver = new SimpleMethodParameterResolver();

    @Override
    public MethodParameterResolver getParameterResolver() {
        return this.methodParameterResolver;
    }
}
