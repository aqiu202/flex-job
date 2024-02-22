package com.github.aqiu202.sched.server.http.path;

import java.util.List;

/**
 * 路径参数解析器
 */
public interface PathParameterResolver {

    List<PathParameter> resolveParameters(String template);
}
