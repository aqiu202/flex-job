package com.github.aqiu202.sched.client.scan;

import com.github.aqiu202.sched.client.anno.ScheduledTarget;
import com.github.aqiu202.sched.core.scan.filter.ClassFilter;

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
