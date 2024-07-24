package com.github.aqiu202.sched.server.http.path;

import java.util.Collection;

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

    default void addPathVariables(Collection<PathVariable> pathVariable) {
        pathVariable.forEach(this::addPathVariable);
    }
}
