package com.github.aqiu202.sched.core.exp;

/**
 * 没有找到key异常（安排定时任务时，未找到key时抛出异常）
 */
public class NoKeyException extends RuntimeException {
    public NoKeyException() {
        super();
    }

    public NoKeyException(String message) {
        super(message);
    }

    public NoKeyException(Throwable cause) {
        super(cause);
    }

    public NoKeyException(String message, Throwable e) {
        super(message, e);
    }
}
