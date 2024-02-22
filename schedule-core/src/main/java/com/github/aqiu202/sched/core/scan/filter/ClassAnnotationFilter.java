package com.github.aqiu202.sched.core.scan.filter;

import com.github.aqiu202.sched.core.util.ReflectionUtils;

import java.lang.annotation.Annotation;

public interface ClassAnnotationFilter extends ClassFilter {
    @Override
    default boolean matches(Class<?> param) {
        return ReflectionUtils.hasAnnotation(param, this.getAnnotationType());
    }

    Class<? extends Annotation> getAnnotationType();

}
