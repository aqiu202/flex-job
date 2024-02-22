package com.github.aqiu202.sched.server.ioc.ex;

/**
 * <b>Bean循环依赖的异常</b>
 * @author xuqiu 2024/1/9 13:38
 **/
public class CircularDependencyException extends RuntimeException{

    public CircularDependencyException() {
    }

    public CircularDependencyException(String message) {
        super(message);
    }

    public CircularDependencyException(String message, Throwable cause) {
        super(message, cause);
    }

    public CircularDependencyException(Throwable cause) {
        super(cause);
    }
}
