package com.github.aqiu202.sched.core.scan.filter;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;

public abstract class AbstractFilters<T> extends LinkedHashSet<Filter<T>> implements Filters<T> {

    protected AbstractFilters(Filter<T>... filters) {
        this.addFilters(Arrays.asList(filters));
    }

    protected AbstractFilters(Collection<Filter<T>> filters) {
        this.addFilters(filters);
    }

    public abstract boolean matches(T param);
}
