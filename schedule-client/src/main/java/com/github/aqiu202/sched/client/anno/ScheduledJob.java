package com.github.aqiu202.sched.client.anno;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Repeatable(ScheduledJobs.class)
@Inherited
public @interface ScheduledJob {

    String DEFAULT_GROUP = "Annotation-Trigger-ScheduledJobs";

    String name() default "";

    String group() default DEFAULT_GROUP;

    String description() default "";

    String cron() default "";

    String zone() default "";

    long period() default -1;

    String parameters() default "";

    TimeUnit periodTimeUnit() default TimeUnit.MILLISECONDS;

    boolean fixedRate() default true;

    long initialDelay() default -1;

    TimeUnit initialDelayTimeUnit() default TimeUnit.MILLISECONDS;

    boolean enableRetry() default true;

    long retryDelay() default 0;

    int retryTimes() default 3;

}
