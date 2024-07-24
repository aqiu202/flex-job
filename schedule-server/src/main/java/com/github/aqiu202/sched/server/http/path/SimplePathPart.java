package com.github.aqiu202.sched.server.http.path;

import java.util.Collections;
import java.util.List;

public class SimplePathPart implements PathPart {

    private final int index;
    private final String pathString;

    public SimplePathPart(int index, String pathString) {
        this.index = index;
        this.pathString = pathString;
    }


    @Override
    public int getIndex() {
        return this.index;
    }


    @Override
    public List<PathParameter> getParameters() {
        return Collections.emptyList();
    }

    @Override
    public String getMatchString() {
        return this.pathString;
    }

}
