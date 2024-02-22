package com.github.aqiu202.sched.server.http;

public class HttpMethodNotSupportedException extends RuntimeException{

    public HttpMethodNotSupportedException(String message) {
        super(message);
    }

    public HttpMethodNotSupportedException(String message, Throwable cause) {
        super(message, cause);
    }

    public HttpMethodNotSupportedException(Throwable cause) {
        super(cause);
    }
}
