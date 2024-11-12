package com.github.aqiu202.sched.client.anno.parser;

import java.lang.annotation.Annotation;

public class SimpleAnnotationParser<T extends Annotation> extends AbstractAnnotationParser<T> {

    public SimpleAnnotationParser(Class<T> annotationClass) {
        super(annotationClass);
    }


}
