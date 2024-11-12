package com.github.aqiu202.sched.client.anno;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Inherited
public @interface ScheduledTarget {

    boolean enabled() default true;

}
