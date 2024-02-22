package com.github.aqiu202.sched.server.http;

public class RepeatHandlerException extends RuntimeException{

    public RepeatHandlerException(String message) {
        super(message);
    }

    public RepeatHandlerException(String message, Throwable cause) {
        super(message, cause);
    }

    public RepeatHandlerException(Throwable cause) {
        super(cause);
    }
}
