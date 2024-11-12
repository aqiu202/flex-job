package com.github.aqiu202.sched.core.trigger;

import java.time.LocalDateTime;

public interface ScopeTrigger extends Trigger {

    LocalDateTime getBeginTime();

    LocalDateTime getEndTime();

}
