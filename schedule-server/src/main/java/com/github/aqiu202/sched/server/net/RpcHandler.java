package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.trans.msg.Operation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RpcHandler {

    int order() default 0;

    /**
     * 可处理的报文类型
     */
    Class<?>[] acceptTypes() default {};
}
