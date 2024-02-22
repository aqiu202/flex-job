package com.github.aqiu202.sched.client.reflect.exp;

public class RuntimeInvokeException extends RuntimeException {
    public RuntimeInvokeException(Throwable e) {
        super(e);
    }

    public RuntimeInvokeException(String message) {
        super(message);
    }

    public RuntimeInvokeException(String message, Throwable e) {
        super(message, e);
    }
}
