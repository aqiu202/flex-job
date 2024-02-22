package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.core.util.StringUtils;

public class SimplePathMatcher implements PathMatcher {

    public static final String ALL = "/**";

    @Override
    public boolean match(HttpPath httpPath, String path) {
        String pathStr = httpPath.getPath();
        if (StringUtils.equals(pathStr, ALL)) {
            return true;
        }
        if (httpPath.hasParameters()) {
            return matchWithParameters(httpPath, path);
        }
        return StringUtils.equalsIgnoreCase(pathStr, path);
    }

    protected boolean matchWithParameters(HttpPath httpPath, String path) {
        return path.matches(httpPath.getRegexPath());
    }

}
