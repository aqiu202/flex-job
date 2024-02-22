package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.core.util.StringUtils;

public abstract class PathUtils {

    public static String handlerPath(String path) {
        if (StringUtils.isBlank(path)) {
            return "/";
        }
        path = path.trim();
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        if (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        int index = path.indexOf('?');
        if (index > 0) {
            path = path.substring(0, index);
        }
        return path;
    }
}
