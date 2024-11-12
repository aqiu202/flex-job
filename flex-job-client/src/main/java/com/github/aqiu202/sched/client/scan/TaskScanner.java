package com.github.aqiu202.sched.client.scan;

import com.github.aqiu202.flex.core.scan.ClassScanner;
import com.github.aqiu202.flex.core.scan.filter.Filters;
import com.github.aqiu202.sched.client.anno.parser.AnnotationScheduledTaskParser;
import com.github.aqiu202.sched.client.anno.parser.SimpleAnnotationScheduledTaskParser;
import com.github.aqiu202.sched.core.clock.ClockProvider;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;
import com.github.aqiu202.sched.core.schedule.Scheduler;
import com.github.aqiu202.sched.core.schedule.Task;
import com.github.aqiu202.sched.core.task.SimpleScheduleTaskFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class TaskScanner {

    private final AnnotationScheduledTaskParser annotationScheduledTaskParser =
            new SimpleAnnotationScheduledTaskParser();

    private ScheduleTaskFactory scheduleTaskFactory = new SimpleScheduleTaskFactory();

    public TaskScanner() {
        this.classScanner = new ClassScanner();
        Filters<Class<?>> classMatchers = this.classScanner.getClassFilters();
        classMatchers.addFilters(Arrays.asList(ScheduledClassAnnotationFilter.instance,
                ScheduledMethodAnnotationsFilter.instance));
    }

    public ScheduleTaskFactory getScheduleTaskFactory() {
        return scheduleTaskFactory;
    }

    public void setScheduleTaskFactory(ScheduleTaskFactory scheduleTaskFactory) {
        this.scheduleTaskFactory = scheduleTaskFactory;
    }

    public void setClockProvider(ClockProvider clockProvider) {
        this.annotationScheduledTaskParser.setClockProvider(clockProvider);
    }

    public AnnotationScheduledTaskParser getAnnotationScheduledTaskParser() {
        return annotationScheduledTaskParser;
    }

    private final ClassScanner classScanner;

    public void scanAndStart(String packageName, Scheduler scheduler) {
        List<Task<?,?>> tasks = this.scan(packageName);
        tasks.forEach(scheduler::schedule);
    }

    public List<Task<?,?>> scan(String packageName) {
        Set<Class<?>> classes = this.classScanner.scanClasses(packageName, true);
        return this.annotationScheduledTaskParser.parse(classes);
    }

    public List<ScheduleTask<?,?>> scanForScheduled(String packageName) {
        Set<Class<?>> classes = this.classScanner.scanClasses(packageName, true);
        return this.annotationScheduledTaskParser.parse(classes).stream().map(this.scheduleTaskFactory::create)
                .collect(Collectors.toList());
    }

    public List<Job<?>> scanForJobs(String packageName) {
        Set<Class<?>> classes = this.classScanner.scanClasses(packageName, true);
        return this.annotationScheduledTaskParser.parse(classes).stream().map(Task::getJob)
                .distinct().collect(Collectors.toList());
    }

}
