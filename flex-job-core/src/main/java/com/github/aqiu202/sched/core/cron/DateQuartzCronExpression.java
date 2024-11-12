package com.github.aqiu202.sched.core.cron;

import java.text.ParseException;
import java.util.Date;

public class DateQuartzCronExpression extends AbstractCronExpression<Date, Date> {

    private final QuartzCronExpression expression;

    protected DateQuartzCronExpression(String expression) {
        super(expression);
        try {
            this.expression = new QuartzCronExpression(expression);
        } catch (ParseException e) {
            throw new RuntimeException("cron表达式格式异常", e);
        }
    }

    @Override
    public Date nextExecution(Date date) {
        return this.expression.getNextValidTimeAfter(date);
    }
}
