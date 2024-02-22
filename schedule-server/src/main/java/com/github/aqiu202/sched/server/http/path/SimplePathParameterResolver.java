package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.core.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class SimplePathParameterResolver implements PathParameterResolver{

    @Override
    public List<PathParameter> resolveParameters(String template) {
        List<PathParameter> parameters = new ArrayList<>();
        String[] ts = template.substring(1).split("/");
        for (int i = 0; i < ts.length; i++) {
            String t = ts[i];
            if (StringUtils.isBlank(t)) {
                continue;
            }
            t = t.trim();
            if (t.startsWith("{") && t.endsWith("}")) {
                parameters.add(new SimplePathParameter(i + 1, t.substring(1, t.length() - 1)));
            }
        }
        return parameters;
    }
}
