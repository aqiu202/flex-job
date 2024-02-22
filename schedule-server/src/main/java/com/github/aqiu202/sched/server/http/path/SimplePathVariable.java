package com.github.aqiu202.sched.server.http.path;

public class SimplePathVariable implements PathVariable{

    private final String name;
    private final String value;

    public SimplePathVariable(String name, String value) {
        int colon = name.indexOf(':');
        if (colon >= 0) {
            this.name = name.substring(0, colon).trim();
        } else {
            this.name = name.trim();
        }
        this.value = value;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getValue() {
        return value;
    }
}
