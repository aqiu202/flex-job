package com.github.aqiu202.sched.server.ioc.ex;

/**
 * <b>无符合要求的Bean的异常</b>
 * @author xuqiu 2024/1/9 13:38
 **/
public class NoSuchBeanException extends RuntimeException{

    public NoSuchBeanException(String message) {
        super(message);
    }

    public NoSuchBeanException(String message, Throwable cause) {
        super(message, cause);
    }

    public NoSuchBeanException(Throwable cause) {
        super(cause);
    }
}
