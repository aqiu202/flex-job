package com.github.aqiu202.sched.core.key;

public interface Key {

    String getName();

    default String getGroup() {
        return null;
    }

}
