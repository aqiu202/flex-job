package com.github.aqiu202.sched.client.anno.parser;

import com.github.aqiu202.sched.client.job.AnnotationJob;
import com.github.aqiu202.sched.client.reflect.parser.SimpleAnnotationParser;
import com.github.aqiu202.sched.client.anno.ScheduledAnnotationEntry;
import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.client.reflect.parser.AnnotationParser;
import com.github.aqiu202.sched.core.clock.SimpleClockWrapper;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.schedule.SimpleTask;
import com.github.aqiu202.sched.core.schedule.Task;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.core.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractAnnotationScheduledTaskParser extends SimpleClockWrapper implements AnnotationScheduledTaskParser {

    private AnnotationParser<ScheduledJob> scheduledJobParser = new SimpleAnnotationParser<>(ScheduledJob.class);

    public AnnotationParser<ScheduledJob> getScheduledJobParser() {
        return scheduledJobParser;
    }

    public void setScheduledJobParser(AnnotationParser<ScheduledJob> scheduledJobParser) {
        this.scheduledJobParser = scheduledJobParser;
    }

    @Override
    public List<Task<?>> parse(Class<?> type) {
        List<Task<?>> annotationScheduledTasks = new ArrayList<>();
        for (Map.Entry<Method, List<ScheduledJob>> entry : this.findJobs(type).entrySet()) {
            Method method = entry.getKey();
            Class<?> returnType = method.getReturnType();
            List<ScheduledJob> jobs = entry.getValue();
            annotationScheduledTasks.addAll(
                    this.arrangeAnnotations(jobs)
                            .stream()
                            .map(ae -> this.convertToTask(method, returnType, ae))
                            .collect(Collectors.toCollection(LinkedHashSet::new)));
        }
        return annotationScheduledTasks;
    }

    public <T> Task<T> convertToTask(Method method, Class<T> returnType,
                                     ScheduledAnnotationEntry annotationEntry) {
        return new SimpleTask<>(this.createTrigger(method, annotationEntry),
                this.createAnnotationJob(method, returnType, annotationEntry),
                this.buildParameters(annotationEntry));
    }

    public abstract <T> AnnotationJob<T> createAnnotationJob(Method method, Class<T> returnType,
                                                             ScheduledAnnotationEntry annotationEntry);

    public abstract Trigger createTrigger(Method method, ScheduledAnnotationEntry annotationEntry);

    public abstract TaskParameters buildParameters(ScheduledAnnotationEntry annotationEntry);

    protected Map<Method, List<ScheduledJob>> findJobs(Class<?> type) {
        return this.getScheduledJobParser().parseClass(type);
    }

    protected Set<ScheduledAnnotationEntry> arrangeAnnotations(Collection<ScheduledJob> jobs) {
        if (CollectionUtils.isEmpty(jobs)) {
            return Collections.emptySet();
        }
        Set<ScheduledAnnotationEntry> entries = new LinkedHashSet<>();
        for (ScheduledJob job : jobs) {
            entries.add(new ScheduledAnnotationEntry(job));
        }
        return entries;
    }

}
