package com.github.aqiu202.sched.client.parser;

import com.github.aqiu202.sched.client.anno.ScheduledAnnotationEntry;
import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.client.anno.parser.SimpleAnnotationScheduledTaskParser;
import com.github.aqiu202.sched.client.job.AnnotationJob;
import com.github.aqiu202.sched.core.key.JobKey;

import java.lang.reflect.Method;

public class SpringAnnotationScheduledTaskParser extends SimpleAnnotationScheduledTaskParser {

    private final SpringMethodInvokerFactory methodInvokerFactory;

    public SpringAnnotationScheduledTaskParser(SpringMethodInvokerFactory methodInvokerFactory) {
        this.methodInvokerFactory = methodInvokerFactory;
    }

    @Override
    public <T > AnnotationJob< T > createAnnotationJob(Method method, Class < T > returnType,
                                                       ScheduledAnnotationEntry annotationEntry) {
        ScheduledJob scheduledJob = annotationEntry.getScheduledJob();
        JobKey jobKey = this.getJobKeyParser().parse(method, scheduledJob);
        return new SpringAnnotationJob<>(method, returnType, scheduledJob, jobKey, this.methodInvokerFactory);
    }

}
