package com.github.aqiu202.sched.core.exp;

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
