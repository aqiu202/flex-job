package com.github.aqiu202.sched.core.scan.filter;

import java.util.Collection;

public class AndClassFilters extends AbstractFilters<Class<?>> {

    public AndClassFilters(ClassFilter... filters) {
        super(filters);
    }

    public AndClassFilters(Collection<Filter<Class<?>>> filters) {
        super(filters);
    }

    @Override
    public boolean matches(Class<?> param) {
        Collection<Filter<Class<?>>> filters = this.getFilters();
        if (filters.isEmpty()) {
            return true;
        }
        return filters.stream().allMatch((m) -> m.matches(param));
    }
}
