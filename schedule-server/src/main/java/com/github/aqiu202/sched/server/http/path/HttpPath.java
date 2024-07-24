package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.util.CollectionUtils;

import java.util.List;

public interface HttpPath {

    String getPath();

    int getLevel();

    List<PathPart> getParts();

    String getRegexPath();

    default boolean hasParameters() {
        return CollectionUtils.isNotEmpty(this.getParts())
                && this.getParts().stream().anyMatch(p -> p instanceof RegexPathPart);
    }

}
