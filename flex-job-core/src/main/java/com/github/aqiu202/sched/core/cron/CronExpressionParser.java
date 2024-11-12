package com.github.aqiu202.sched.core.cron;

public interface CronExpressionParser<S, T> {

    CronExpression<S, T> parser(String expression);
}
