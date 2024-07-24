package com.github.aqiu202.sched.server.http.path;

import java.util.HashMap;
import java.util.Map;

public class SimplePathVariables implements PathVariables {

    private final Map<String, PathVariable> variableMap = new HashMap<>();

    @Override
    public PathVariable getPathVariable(String name) {
        return this.variableMap.get(name);
    }

    @Override
    public void addPathVariable(PathVariable pathVariable) {
        this.variableMap.put(pathVariable.getName(), pathVariable);
    }
}
