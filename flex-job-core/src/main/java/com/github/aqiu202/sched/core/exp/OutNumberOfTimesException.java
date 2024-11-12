package com.github.aqiu202.sched.core.exp;

/**
 * 超出次数异常（定时任务重试超出重试次数时抛出的异常）
 */
public class OutNumberOfTimesException extends RuntimeException {

    public OutNumberOfTimesException(String message, Throwable e) {
        super(message, e);
    }
}
