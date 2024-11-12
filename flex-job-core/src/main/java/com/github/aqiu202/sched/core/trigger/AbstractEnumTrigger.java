package com.github.aqiu202.sched.core.trigger;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

public abstract class AbstractEnumTrigger extends AbstractScopeTrigger {

    @Override
    public ZonedDateTime getNextExecutionTime(Clock clock) {
        ZoneId zone = clock.getZone();
        List<LocalDateTime> enumDateTimes = this.getSortedDateTimes();
        for (LocalDateTime enumDateTime : enumDateTimes) {
            ZonedDateTime zonedDateTime = ZonedDateTime.of(enumDateTime, zone);
            if (ZonedDateTime.now(zone).isBefore(zonedDateTime)) {
                return zonedDateTime;
            }
        }
        return null;
    }

    /**
     * 获取已经正序排列的时间集合
     * @return 正序排列的时间集合
     */
    protected abstract List<LocalDateTime> getSortedDateTimes();
}
