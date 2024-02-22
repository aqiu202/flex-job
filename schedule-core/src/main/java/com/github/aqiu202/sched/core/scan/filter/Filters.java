package com.github.aqiu202.sched.core.scan.filter;

import java.util.Collection;

public interface Filters<T> extends Filter<T>, Collection<Filter<T>> {

    default void addFilter(Filter<T> filter) {
        this.add(filter);
    }

    default void addFilters(Collection<Filter<T>> filters) {
        this.addAll(filters);
    }

    default Collection<Filter<T>> getFilters() {
        return this;
    }
}
