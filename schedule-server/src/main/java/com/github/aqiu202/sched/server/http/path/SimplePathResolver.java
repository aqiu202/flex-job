package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.core.util.StringUtils;

public class SimplePathResolver implements PathVariableResolver {

    @Override
    public PathVariables resolve(String template, String path) {
        SimplePathVariables pathVariables = new SimplePathVariables();
        String[] ts = template.split("/");
        String[] ps = path.split("/");
        if (ts.length != ps.length) {
            return null;
        }
        for (int i = 0; i < ts.length; i++) {
            String t = ts[i];
            if (StringUtils.isBlank(t)) {
                continue;
            }
            t = t.trim();
            if (t.startsWith("{") && t.endsWith("}")) {
                pathVariables.addPathVariable(new SimplePathVariable(t.substring(1, t.length() - 1), ps[i]));
            }
        }
        return pathVariables;
    }

}
