package com.github.aqiu202.sched.server.http.path;

import java.util.List;

/**
 * 路径部分
 */
public interface PathPart {

    int getIndex();

    List<PathParameter> getParameters();

    String getMatchString();

}
