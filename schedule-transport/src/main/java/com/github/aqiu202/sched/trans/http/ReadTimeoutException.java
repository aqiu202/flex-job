package com.github.aqiu202.sched.trans.http;

public class ReadTimeoutException extends RuntimeException{
    public ReadTimeoutException() {
    }

    public ReadTimeoutException(String message) {
        super(message);
    }

    public ReadTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }

    public ReadTimeoutException(Throwable cause) {
        super(cause);
    }
}
