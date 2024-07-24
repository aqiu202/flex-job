package com.github.aqiu202.sched.server.http.path;

public interface PathVariableResolver {

    PathVariables resolve(HttpPath template, String path);
}
