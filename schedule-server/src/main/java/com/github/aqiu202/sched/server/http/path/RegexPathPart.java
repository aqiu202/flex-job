package com.github.aqiu202.sched.server.http.path;

import java.util.List;

public class RegexPathPart implements PathPart {

    private final int index;
    private final List<PathParameter> parameters;
    private final String regex;

    public RegexPathPart(int index, List<PathParameter> parameters, String regex) {
        this.index = index;
        this.parameters = parameters;
        this.regex = regex;
    }

    @Override
    public int getIndex() {
        return this.index;
    }

    @Override
    public List<PathParameter> getParameters() {
        return this.parameters;
    }

    @Override
    public String getMatchString() {
        return this.regex;
    }
}
