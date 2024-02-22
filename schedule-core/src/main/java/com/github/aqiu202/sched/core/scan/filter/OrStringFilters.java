package com.github.aqiu202.sched.core.scan.filter;

import java.util.Collection;

public class OrStringFilters extends AbstractFilters<String> {

    public OrStringFilters(ClassNameFilter... matchers) {
        super(matchers);
    }

    public OrStringFilters(Collection<Filter<String>> filters) {
        super(filters);
    }

    @Override
    public boolean matches(String param) {
        return this.getFilters().stream().anyMatch(m -> m.matches(param));
    }
}
