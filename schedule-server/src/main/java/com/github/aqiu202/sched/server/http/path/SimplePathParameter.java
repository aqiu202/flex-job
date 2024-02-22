package com.github.aqiu202.sched.server.http.path;

import java.util.Objects;

public class SimplePathParameter implements PathParameter {

    private final int index;
    private final String name;

    private final String regex;

    public SimplePathParameter(int index, String symbol) {
        this.index = index;
        int colon = symbol.indexOf(':');
        if (colon >= 0) {
            this.name = symbol.substring(0, colon).trim();
            this.regex = symbol.substring(colon + 1).trim();
        } else {
            this.name = symbol.trim();
            this.regex = null;
        }
    }


    @Override
    public int getIndex() {
        return this.index;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getRegex() {
        return regex;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        SimplePathParameter that = (SimplePathParameter) object;
        return index == that.index && Objects.equals(name, that.name) && Objects.equals(regex, that.regex);
    }

    @Override
    public int hashCode() {
        return Objects.hash(index, name, regex);
    }
}
