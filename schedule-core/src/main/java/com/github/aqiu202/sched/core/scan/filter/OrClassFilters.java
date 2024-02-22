package com.github.aqiu202.sched.core.scan.filter;

import java.util.Collection;

public class OrClassFilters extends AbstractFilters<Class<?>> {

    public OrClassFilters(ClassFilter... matchers) {
        super(matchers);
    }

    public OrClassFilters(Collection<Filter<Class<?>>> filters) {
        super(filters);
    }

    @Override
    public boolean matches(Class<?> param) {
        return this.getFilters().stream().anyMatch(m -> m.matches(param));
    }
}
