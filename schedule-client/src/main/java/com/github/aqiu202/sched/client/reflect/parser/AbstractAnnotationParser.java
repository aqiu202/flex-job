package com.github.aqiu202.sched.client.reflect.parser;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

public abstract class AbstractAnnotationParser<T extends Annotation> implements AnnotationParser<T> {

    private final Class<T> annotationClass;

    public AbstractAnnotationParser(Class<T> annotationClass) {
        this.annotationClass = annotationClass;
    }

    public Class<T> getAnnotationClass() {
        return annotationClass;
    }

    @Override
    public List<T> parseMethod(Method method) {
        Class<T> ac = this.getAnnotationClass();
        T[] annotations = method.getDeclaredAnnotationsByType(ac);
        return Arrays.asList(annotations);
    }
}
