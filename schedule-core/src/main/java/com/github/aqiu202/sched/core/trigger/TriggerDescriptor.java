package com.github.aqiu202.sched.core.trigger;


import com.github.aqiu202.sched.core.util.StringUtils;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class TriggerDescriptor implements Cloneable {

    private String zone;
    private Boolean fixedRate;
    private String cron;
    /**
     * 周期（单位：毫秒）
     */
    private long period;
    /**
     * 初始延迟（单位：毫秒）
     */
    private long initialDelay;
    /**
     * 是否立即执行
     */
    private boolean immediately;

    public String getZone() {
        return zone;
    }

    public TriggerDescriptor setZone(String zone) {
        this.zone = zone;
        return this;
    }

    public Boolean getFixedRate() {
        return fixedRate;
    }

    public TriggerDescriptor setFixedRate(Boolean fixedRate) {
        this.fixedRate = fixedRate;
        return this;
    }

    public String getCron() {
        return cron;
    }

    public TriggerDescriptor setCron(String cron) {
        this.cron = cron;
        return this;
    }

    public long getPeriod() {
        return period;
    }

    public TriggerDescriptor setPeriod(long period) {
        this.period = period;
        return this;
    }

    public long getInitialDelay() {
        return initialDelay;
    }

    public TriggerDescriptor setInitialDelay(long initialDelay) {
        this.initialDelay = initialDelay;
        return this;
    }

    public boolean isImmediately() {
        return immediately;
    }

    public TriggerDescriptor setImmediately(boolean immediately) {
        this.immediately = immediately;
        return this;
    }

    public Trigger toTrigger() {
        AbstractTrigger trigger;
        String cron = this.getCron();
        if (StringUtils.isNotBlank(cron)) {
            trigger = CronTrigger.builder().cron(cron).build();
        } else {
            trigger = SimpleTrigger.builder()
                    .delay(this.getInitialDelay(), TimeUnit.MILLISECONDS)
                    .period(this.getPeriod(), TimeUnit.MILLISECONDS).build()
                    .setFixedRate(Boolean.TRUE.equals(this.getFixedRate()));
        }
        trigger.setZoneId(this.getZone());
        trigger.setImmediately(this.isImmediately());
        return trigger;
    }

    @Override
    public String toString() {
        return "TriggerDescriptor{" +
                "zone='" + zone + '\'' +
                ", fixedRate=" + fixedRate +
                ", cron='" + cron + '\'' +
                ", period=" + period +
                ", initialDelay=" + initialDelay +
                ", immediately=" + immediately +
                '}';
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        TriggerDescriptor that = (TriggerDescriptor) object;
        if (StringUtils.isNotBlank(this.cron) && StringUtils.isNotEmpty(that.cron)) {
            return immediately == that.immediately && Objects.equals(zone, that.zone) && Objects.equals(cron, that.cron);
        } else {
            return period == that.period && initialDelay == that.initialDelay && immediately == that.immediately && Objects.equals(zone, that.zone) && Objects.equals(fixedRate, that.fixedRate);
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(zone, fixedRate, cron, period, initialDelay, immediately);
    }

    @Override
    public TriggerDescriptor clone() {
        try {
            return (TriggerDescriptor) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
