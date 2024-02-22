package com.github.aqiu202.sched.client.anno;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 配合 {@link ScheduledJob} 注解进行更多重试配置
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface Retry {

    int value() default 3;

    Class<? extends Throwable>[] include() default {};

    Class<? extends Throwable>[] exclude() default {};

    /**
     * 重试间隔
     */
    long delay() default 0;

    /**
     * 重试间隔时间单位
     */
    TimeUnit delayTimeUnit() default TimeUnit.MILLISECONDS;

}
