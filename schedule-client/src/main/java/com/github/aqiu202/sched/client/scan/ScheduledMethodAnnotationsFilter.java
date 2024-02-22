package com.github.aqiu202.sched.client.scan;

import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.core.scan.filter.MethodAnnotationFilter;

import java.lang.annotation.Annotation;

public class ScheduledMethodAnnotationsFilter implements MethodAnnotationFilter {

    public static final ScheduledMethodAnnotationsFilter instance = new ScheduledMethodAnnotationsFilter();

    private ScheduledMethodAnnotationsFilter() {
    }

    @Override
    public Class<? extends Annotation> getAnnotationType() {
        return ScheduledJob.class;
    }
}
