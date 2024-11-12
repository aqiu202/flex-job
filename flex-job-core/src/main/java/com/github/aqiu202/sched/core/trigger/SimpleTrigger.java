package com.github.aqiu202.sched.core.trigger;


import java.time.*;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class SimpleTrigger extends AbstractScopeTrigger {

    private static final int DEFAULT_TIME_QUEUE_SIZE = 3;

    private final Queue<ZonedDateTime> timeQueue = new LinkedBlockingQueue<>();
    private Duration delay = Duration.ZERO;
    private Duration period = Duration.ofSeconds(1);
    private volatile boolean first = true;
    private int queueSize = DEFAULT_TIME_QUEUE_SIZE;

    private boolean fixedRate = true;

    public boolean isFixedRate() {
        return fixedRate;
    }

    public AbstractTrigger setFixedRate(boolean fixedRate) {
        this.fixedRate = fixedRate;
        return this;
    }

    public SimpleTrigger() {
        super();
    }

    public SimpleTrigger(Duration delay, Duration period) {
        super();
        this.delay = delay;
        this.period = period;
    }

    public SimpleTrigger(Duration period) {
        this.period = period;
    }

    @Override
    public ZonedDateTime getNextExecutionTime(Clock clock) {
        return this.fixedRate ? this.getCachedExecutionTime(clock) : this.getExecutionTime(clock);
    }

    public ZonedDateTime getCachedExecutionTime(Clock clock) {
        ZonedDateTime executionTime;
        if (this.timeQueue.isEmpty()) {
            executionTime = this.getExecutionTime(clock);
            this.initQueue(executionTime);
        } else {
            executionTime = this.timeQueue.poll();
            this.appendToQueue(executionTime);
        }
        return executionTime;
    }

    public ZonedDateTime getExecutionTime(Clock clock) {
        Instant instant = clock.instant();
        ZoneId zoneId = clock.getZone();
        ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(instant, zoneId);
        if (this.first) {
            this.first = false;
            Duration delay = this.getDelay();
            if (!delay.isNegative()) {
                zonedDateTime = zonedDateTime.plus(delay);
            }
        }
        return zonedDateTime.plus(this.getPeriod());
    }

    public void resetQueue() {
        if(this.fixedRate) {
            this.timeQueue.clear();
        }
    }

    protected void initQueue(ZonedDateTime first) {
        for (int i = 1; i <= this.queueSize; i++) {
            this.timeQueue.add(first.plus(this.getPeriod().multipliedBy(i)));
        }
    }

    protected void appendToQueue(ZonedDateTime first) {
        this.timeQueue.add(first.plus(this.getPeriod().multipliedBy(this.queueSize)));
    }

    @Override
    public TriggerDescriptor toTriggerDescriptor() {
        TriggerDescriptor triggerDescriptor = super.toTriggerDescriptor();
        triggerDescriptor.setPeriod(this.getPeriod().toMillis());
        triggerDescriptor.setInitialDelay(this.getDelay().toMillis());
        return triggerDescriptor;
    }

    public int getQueueSize() {
        return queueSize;
    }

    public void setQueueSize(int queueSize) {
        this.queueSize = queueSize;
    }

    public SimpleTrigger setDelay(Duration delay) {
        this.delay = delay;
        return this;
    }

    public SimpleTrigger setPeriod(Duration period) {
        this.period = period;
        return this;
    }

    public Duration getDelay() {
        return delay;
    }

    public Duration getPeriod() {
        return period;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private Builder() {
        }

        private boolean fixedRate = true;
        private Duration delay = Duration.ZERO;
        private Duration period;

        public Builder enableFixedRate() {
            this.fixedRate = true;
            return this;
        }

        public Builder disableFixedRate() {
            this.fixedRate = false;
            return this;
        }

        public Builder delay(Duration delay) {
            if (!delay.isNegative()) {
                this.delay = delay;
            }
            return this;
        }

        public Builder delay(long delay, TimeUnit timeUnit) {
            if (delay > 0) {
                this.delay = Duration.ofMillis(timeUnit.toMillis(delay));
            }
            return this;
        }

        public Builder period(Duration period) {
            if (!period.isNegative()) {
                this.period = period;
            }
            return this;
        }

        public Builder period(long period, TimeUnit timeUnit) {
            if (period > 0) {
                this.period = Duration.ofMillis(timeUnit.toMillis(period));
            }
            return this;
        }

        public SimpleTrigger build() {
            SimpleTrigger simpleTrigger = new SimpleTrigger();
            simpleTrigger.setFixedRate(this.fixedRate);
            return simpleTrigger.setDelay(this.delay).setPeriod(this.period);
        }
    }
}
