package com.github.aqiu202.sched.core.cron;

public interface CronExpression<S, T> {

    String getExpression();

    T nextExecution(S s);
}
