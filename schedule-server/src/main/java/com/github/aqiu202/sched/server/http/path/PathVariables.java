package com.github.aqiu202.sched.server.http.path;

public interface PathVariables {

    PathVariable getPathVariable(String name);

    default String getPathVariableValue(String name) {
        PathVariable pathVariable = this.getPathVariable(name);
        if (pathVariable == null) {
            return null;
        }
        return pathVariable.getValue();
    }

    void addPathVariable(PathVariable pathVariable);
}
