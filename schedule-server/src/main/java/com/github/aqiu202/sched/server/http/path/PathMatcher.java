package com.github.aqiu202.sched.server.http.path;

public interface PathMatcher {

    boolean match(HttpPath httpPath, String path);
}
