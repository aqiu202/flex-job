package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.core.util.StringUtils;

/**
 * 路径参数
 */
public interface PathParameter {

    int getIndex();

    String getName();

    String getRegex();

    default boolean hasRegex() {
        return StringUtils.isNotBlank(this.getRegex());
    }
}
