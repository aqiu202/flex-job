package com.github.aqiu202.sched.server.http.path;

import com.github.aqiu202.sched.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SimplePathVariableResolver implements PathVariableResolver {

    @Override
    public PathVariables resolve(HttpPath template, String path) {
        SimplePathVariables pathVariables = new SimplePathVariables();
        List<PathPart> parts = template.getParts();
        String[] ps = path.substring(1).split("/");
        int length = parts.size();
        if (length != ps.length) {
            return null;
        }
        for (int i = 0; i < parts.size(); i++) {
            PathPart part = parts.get(i);
            if (part instanceof RegexPathPart) {
                List<PathVariable> variables = this.resolveWithParameters(((RegexPathPart) part), ps[i]);
                if (CollectionUtils.isNotEmpty(variables)) {
                    pathVariables.addPathVariables(variables);
                }
            }
        }
        return pathVariables;
    }

    protected List<PathVariable> resolveWithParameters(RegexPathPart part, String p) {
        List<PathVariable> pathVariables = new ArrayList<>();
        String regex = part.getMatchString();
        Pattern p1 = Pattern.compile(regex);
        Matcher m1 = p1.matcher(p);
        if (m1.find()) {
            List<PathParameter> parameters = part.getParameters();
            for (PathParameter parameter : parameters) {
                String name = parameter.getName();
                pathVariables.add(new SimplePathVariable(name, m1.group(name)));
            }
        }
        return pathVariables;
    }

}
