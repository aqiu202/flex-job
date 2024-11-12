package com.github.aqiu202.sched.core.trigger;

import com.github.aqiu202.sched.core.cron.CronExpression;
import com.github.aqiu202.sched.core.cron.CronExpressionParser;
import com.github.aqiu202.sched.core.cron.NewQuartzCronExpression;

import java.time.Clock;
import java.time.ZonedDateTime;

public class CronTrigger extends AbstractScopeTrigger {

    private final CronExpression<Clock, ZonedDateTime> cronExpression;

    public CronTrigger(CronExpression<Clock, ZonedDateTime> cronExpression) {
        this.cronExpression = cronExpression;
    }

    @Override
    public ZonedDateTime getNextExecutionTime(Clock clock) {
        return this.cronExpression.nextExecution(clock);
    }

    @Override
    public TriggerDescriptor toTriggerDescriptor() {
        TriggerDescriptor triggerDescriptor = super.toTriggerDescriptor();
        triggerDescriptor.setCron(this.cronExpression.getExpression());
        return triggerDescriptor;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private static CronExpressionParser<Clock, ZonedDateTime> defaultExpressionParser =
                NewQuartzCronExpression::new;

        public static void setDefaultExpressionParser(CronExpressionParser<Clock, ZonedDateTime> expressionParser) {
            defaultExpressionParser = expressionParser;
        }

        private Builder() {
        }

        private CronExpression<Clock, ZonedDateTime> cronExpression;

        public Builder cron(String cron) {
            this.cronExpression = defaultExpressionParser.parser(cron);
            return this;
        }

        public Builder cron(CronExpression<Clock, ZonedDateTime> cronExpression) {
            this.cronExpression = cronExpression;
            return this;
        }

        public CronTrigger build() {
            if (this.cronExpression == null) {
                throw new IllegalArgumentException("cron表达式不能为空");
            }
            return new CronTrigger(this.cronExpression);
        }
    }
}
