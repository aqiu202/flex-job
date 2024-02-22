package com.github.aqiu202.sched.core.scan.filter;

import com.github.aqiu202.sched.core.util.ReflectionUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

public interface MethodAnnotationFilter extends ClassFilter {

    @Override
    default boolean matches(Class<?> param) {
        return ReflectionUtils.getAllMethod(param).stream()
                .anyMatch(this::methodMatches);
    }

    default boolean methodMatches(Method method) {
        return ReflectionUtils.hasAnnotation(method, this.getAnnotationType());
    }

    Class<? extends Annotation> getAnnotationType();

}
