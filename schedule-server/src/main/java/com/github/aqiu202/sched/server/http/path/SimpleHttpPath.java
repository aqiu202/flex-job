package com.github.aqiu202.sched.server.http.path;

import java.util.List;
import java.util.Objects;

public class SimpleHttpPath implements HttpPath {
    private final String path;
    private final int level;
    private final List<PathParameter> parameters;
    private Boolean hasRegexParameter;
    private String regexPath;

    public SimpleHttpPath(String path, List<PathParameter> parameters) {
        this.path = path;
        this.level = path.substring(1).split("/").length;
        this.parameters = parameters;
    }

    @Override
    public boolean hasParameters() {
        if (this.hasRegexParameter == null) {
            this.hasRegexParameter = HttpPath.super.hasParameters();
        }
        return this.hasRegexParameter;
    }

    @Override
    public String getPath() {
        return path;
    }

    @Override
    public int getLevel() {
        return level;
    }

    @Override
    public List<PathParameter> getParameters() {
        return parameters;
    }

    @Override
    public String getRegexPath() {
        if (this.regexPath == null) {
            if (this.hasParameters()) {
                String path = this.getPath();
                String[] pathArray = path.substring(1).split("/");
                for (PathParameter parameter : this.getParameters()) {
                    if (parameter.hasRegex()) {
                        pathArray[parameter.getIndex() - 1] = parameter.getRegex();
                    } else {
                        pathArray[parameter.getIndex() - 1] = "[^/]+";
                    }
                }
                this.regexPath = "/" + String.join("/", pathArray);
            } else {
                this.regexPath = this.path;
            }
        }
        return this.regexPath;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        SimpleHttpPath httpPath = (SimpleHttpPath) object;
        return level == httpPath.level && Objects.equals(path, httpPath.path) && Objects.equals(parameters, httpPath.parameters);
    }

    @Override
    public int hashCode() {
        return Objects.hash(path, level, parameters);
    }

}
