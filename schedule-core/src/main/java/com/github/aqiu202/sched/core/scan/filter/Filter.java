package com.github.aqiu202.sched.core.scan.filter;

public interface Filter<T> {

    boolean matches(T param);
}
