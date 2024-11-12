package com.github.aqiu202.sched.core.trigger;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public abstract class AbstractScopeTrigger extends AbstractTrigger implements ScopeTrigger {

    private LocalDateTime beginTime;
    private LocalDateTime endTime;

    public AbstractScopeTrigger setBeginTime(LocalDateTime beginTime) {
        this.beginTime = beginTime;
        return this;
    }

    public AbstractScopeTrigger setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
        return this;
    }

    @Override
    public LocalDateTime getBeginTime() {
        return this.beginTime;
    }

    @Override
    public LocalDateTime getEndTime() {
        return this.endTime;
    }

    @Override
    public ZonedDateTime nextExecutionTime(Clock clock) {
        ZoneId zone = clock.getZone();
        LocalDateTime bTime = this.getBeginTime();
        ZonedDateTime beginTime = null;
        if (bTime != null) {
            beginTime = ZonedDateTime.of(this.getBeginTime(), zone);
        }
        LocalDateTime eTime = this.getEndTime();
        ZonedDateTime endTime = null;
        if (eTime != null) {
            endTime = ZonedDateTime.of(this.getEndTime(), zone);
        }
        ZonedDateTime nextExecutionTime = this.getNextExecutionTime(clock);
        if ((beginTime != null && beginTime.isAfter(nextExecutionTime)) ||
                (endTime != null && endTime.isBefore(nextExecutionTime))) {
            return null;
        }
        return nextExecutionTime;
    }

    protected abstract ZonedDateTime getNextExecutionTime(Clock clock);

}
