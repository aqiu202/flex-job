package com.github.aqiu202.sched.client.reflect.parser;

import com.github.aqiu202.sched.core.util.CollectionUtils;
import com.github.aqiu202.sched.core.util.ReflectionUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface AnnotationParser<T extends Annotation> {

    default Map<Method, List<T>> parseClass(Class<?> type) {
        Map<Method, List<T>> result = new HashMap<>();
        for (Method method : this.getMethodByClass(type)) {
            List<T> jobs = this.parseMethod(method);
            if (CollectionUtils.isNotEmpty(jobs)) {
                result.put(method, jobs);
            }
        }
        return result;
    }

    List<T> parseMethod(Method method);

    default List<Method> getMethodByClass(Class<?> type) {
        return ReflectionUtils.getAllMethod(type).getMethods();
    }

}
