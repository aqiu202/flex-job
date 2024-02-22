package com.github.aqiu202.sched.server.http.path;

public interface PathVariableResolver {

    PathVariables resolve(String template, String path);
}
