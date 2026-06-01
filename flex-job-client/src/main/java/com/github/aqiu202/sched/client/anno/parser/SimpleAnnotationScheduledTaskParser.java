package com.github.aqiu202.sched.client.anno.parser;

import com.github.aqiu202.sched.client.job.AnnotationJob;
import com.github.aqiu202.sched.client.job.MethodInvokerFactory;
import com.github.aqiu202.sched.client.job.SimpleMethodInvokerFactory;
import com.github.aqiu202.sched.client.trigger.AnnotationTrigger;
import com.github.aqiu202.sched.client.anno.ScheduledAnnotationEntry;
import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.flex.util.StringUtils;

import java.lang.reflect.Method;

public class SimpleAnnotationScheduledTaskParser extends AbstractAnnotationScheduledTaskParser {

    private final MethodInvokerFactory methodInvokerFactory;

    private JobKeyParser jobKeyParser = new SimpleJobKeyParser();

    public SimpleAnnotationScheduledTaskParser(MethodInvokerFactory methodInvokerFactory) {
        this.methodInvokerFactory = methodInvokerFactory;
    }

    public SimpleAnnotationScheduledTaskParser() {
        this(SimpleMethodInvokerFactory.INSTANCE);
    }

        @Override
        public <T > AnnotationJob < T > createAnnotationJob(Method method, Class < T > returnType,
                ScheduledAnnotationEntry annotationEntry) {
            ScheduledJob scheduledJob = annotationEntry.getScheduledJob();
            JobKey jobKey = this.getJobKeyParser().parse(method, scheduledJob);
            return new AnnotationJob<>(method, returnType, scheduledJob, jobKey, this.methodInvokerFactory);
        }

        @Override
        public Trigger createTrigger (Method method, ScheduledAnnotationEntry annotationEntry){
            return new AnnotationTrigger(annotationEntry.getScheduledJob());
        }

        @Override
        public TaskParameters buildParameters (ScheduledAnnotationEntry annotationEntry){
            ScheduledJob scheduledJob = annotationEntry.getScheduledJob();
            String parameters = scheduledJob.parameters();
            if (StringUtils.isNotBlank(parameters)) {
                return new TaskParameters(parameters);
            }
            return null;
        }

        public JobKeyParser getJobKeyParser () {
            return jobKeyParser;
        }

        public void setJobKeyParser (JobKeyParser jobKeyParser){
            this.jobKeyParser = jobKeyParser;
        }

    }
