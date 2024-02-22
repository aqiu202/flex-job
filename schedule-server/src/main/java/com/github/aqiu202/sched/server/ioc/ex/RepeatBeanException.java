package com.github.aqiu202.sched.server.ioc.ex;

/**
 * <b>重复Bean异常</b>
 * @author xuqiu 2024/1/9 13:38
 **/
public class RepeatBeanException extends RuntimeException{

    public RepeatBeanException(String message) {
        super(message);
    }

    public RepeatBeanException(String message, Throwable cause) {
        super(message, cause);
    }

    public RepeatBeanException(Throwable cause) {
        super(cause);
    }
}
