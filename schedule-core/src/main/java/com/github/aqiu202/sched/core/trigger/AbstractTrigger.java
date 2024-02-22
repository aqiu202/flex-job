package com.github.aqiu202.sched.core.trigger;


public abstract class AbstractTrigger implements Trigger {

    private String zoneId;

    private boolean immediately = false;

    public AbstractTrigger() {
    }

    @Override
    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }

    @Override
    public boolean isImmediately() {
        return immediately;
    }

    public void setImmediately(boolean immediately) {
        this.immediately = immediately;
    }

    @Override
    public TriggerDescriptor toTriggerDescriptor() {
        TriggerDescriptor triggerDescriptor = new TriggerDescriptor();
        if (this instanceof SimpleTrigger) {
            triggerDescriptor.setFixedRate(Boolean.TRUE.equals(((SimpleTrigger) this).isFixedRate()));
        }
        triggerDescriptor.setZone(this.getZoneId());
        return triggerDescriptor;
    }
}
