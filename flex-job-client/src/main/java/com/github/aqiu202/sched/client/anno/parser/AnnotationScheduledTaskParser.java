package com.github.aqiu202.sched.client.anno.parser;

import com.github.aqiu202.sched.core.clock.ClockWrapper;
import com.github.aqiu202.sched.core.schedule.Task;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public interface AnnotationScheduledTaskParser extends ClockWrapper {

    List<Task<?,?>> parse(Class<?> type);

    default List<Task<?,?>> parse(Collection<Class<?>> types) {
        List<Task<?,?>> annotationTasks = new ArrayList<>();
        for (Class<?> type : types) {
            annotationTasks.addAll(this.parse(type));
        }
        return annotationTasks;
    }

}
