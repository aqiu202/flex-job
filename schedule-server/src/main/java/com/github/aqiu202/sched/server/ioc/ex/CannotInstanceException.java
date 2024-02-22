package com.github.aqiu202.sched.server.ioc.ex;

/**
 * <b>Bean无法实例化异常</b>
 * @author xuqiu 2024/1/9 13:38
 **/
public class CannotInstanceException extends RuntimeException{

    public CannotInstanceException() {
    }

    public CannotInstanceException(String message) {
        super(message);
    }

    public CannotInstanceException(String message, Throwable cause) {
        super(message, cause);
    }

    public CannotInstanceException(Throwable cause) {
        super(cause);
    }
}
