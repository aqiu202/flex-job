package com.github.aqiu202.sched.server.ioc.ex;

/**
 * <b>符合要求的Bean不止一个，但是只需要一个时会报该异常</b>
 * @author xuqiu 2024/1/9 13:38
 **/
public class UniqueBeanException extends RuntimeException{

    public UniqueBeanException(String message) {
        super(message);
    }

    public UniqueBeanException(String message, Throwable cause) {
        super(message, cause);
    }

    public UniqueBeanException(Throwable cause) {
        super(cause);
    }
}
