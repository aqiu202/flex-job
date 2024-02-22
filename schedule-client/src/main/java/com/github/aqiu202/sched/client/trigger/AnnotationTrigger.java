package com.github.aqiu202.sched.client.trigger;

import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.core.trigger.*;
import com.github.aqiu202.sched.core.util.StringUtils;

import java.time.Clock;
import java.time.ZonedDateTime;

public class AnnotationTrigger implements Trigger {

    private final Trigger trigger;

    public AnnotationTrigger(ScheduledJob annotation) {
        this.trigger = this.toTrigger(annotation);
    }

    @Override
    public ZonedDateTime nextExecutionTime(Clock clock) {
        return this.trigger.nextExecutionTime(clock);
    }

    @Override
    public String getZoneId() {
        return this.trigger.getZoneId();
    }

    @Override
    public TriggerDescriptor toTriggerDescriptor() {
        return this.trigger.toTriggerDescriptor();
    }

    public Trigger toTrigger(ScheduledJob anno) {
        AbstractTrigger trigger;
        String cron = anno.cron();
        if (StringUtils.isNotBlank(cron)) {
            trigger = CronTrigger.builder().cron(cron).build();
        } else {
            trigger = SimpleTrigger.builder()
                    .delay(anno.initialDelay(), anno.initialDelayTimeUnit())
                    .period(anno.period(), anno.periodTimeUnit())
                    .build().setFixedRate(anno.fixedRate());
        }
        trigger.setZoneId(anno.zone());
        return trigger;
    }
}
