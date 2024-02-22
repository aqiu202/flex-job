package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.core.util.CollectionUtils;

import java.util.List;

public interface HttpPath {

    String getPath();

    int getLevel();

    List<PathParameter> getParameters();

    String getRegexPath();

    default boolean hasParameters() {
        return CollectionUtils.isNotEmpty(this.getParameters());
    }

    default boolean hasRegexParameter() {
        if (CollectionUtils.isEmpty(this.getParameters())) {
            return false;
        }
        for (PathParameter parameter : this.getParameters()) {
            if (parameter.hasRegex()) {
                return true;
            }
        }
        return false;
    }
}
