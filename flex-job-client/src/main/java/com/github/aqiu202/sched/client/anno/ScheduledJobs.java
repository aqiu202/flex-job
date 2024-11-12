package com.github.aqiu202.sched.client.anno;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
@Inherited
public @interface ScheduledJobs {

    ScheduledJob[] value() default {};
}
