package com.github.aqiu202.sched.core.safe;

public interface SafeResource {

    boolean isAvailable();

    void setAvailable(boolean available);
}
