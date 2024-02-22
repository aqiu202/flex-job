package com.github.aqiu202.sched.client.anno.parser;

import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.util.ReflectionUtils;
import com.github.aqiu202.sched.core.util.StringUtils;

import java.lang.reflect.Method;

public class SimpleJobKeyParser implements JobKeyParser {

    @Override
    public JobKey parse(Method method, ScheduledJob annotation) {
        JobKey.Builder builder = JobKey.builder().group(annotation.group());
        String name = annotation.name();
        if (StringUtils.isBlank(name)) {
            name = this.resolveWithMethod(method, ReflectionUtils.generateMethodKey(method), annotation);
        }
        return builder.name(name).build();
    }

    protected String resolveWithMethod(Method method, String fullMethodPath, ScheduledJob triggerAnnotation) {
        return "T-" + this.generateSimpleMethodName(method) + "@" + this.generateHashCode(fullMethodPath, triggerAnnotation);
    }

    private String generateSimpleMethodName(Method method) {
        return method.getDeclaringClass().getSimpleName() + "." + method.getName();
    }

    private String generateHashCode(String fullMethodPath, ScheduledJob triggerAnnotation) {
        return this.getHashHexString(fullMethodPath,
                triggerAnnotation.cron(),
                triggerAnnotation.fixedRate(),
                triggerAnnotation.period(), triggerAnnotation.periodTimeUnit().ordinal(),
                triggerAnnotation.initialDelay(), triggerAnnotation.initialDelayTimeUnit().ordinal(),
                triggerAnnotation.zone());
    }

}
