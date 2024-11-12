package com.github.aqiu202.sched.client.scan;

import com.github.aqiu202.flex.core.scan.filter.ClassFilter;
import com.github.aqiu202.sched.client.anno.ScheduledTarget;

public class ScheduledClassAnnotationFilter implements ClassFilter {

    public static final ScheduledClassAnnotationFilter instance = new ScheduledClassAnnotationFilter();

    private ScheduledClassAnnotationFilter() {
    }

    @Override
    public boolean matches(Class<?> param) {
        ScheduledTarget anno = param.getAnnotation(ScheduledTarget.class);
        return anno != null && anno.enabled();
    }

}
