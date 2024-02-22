package com.github.aqiu202.sched.core.server;

public interface SafeResource {

    boolean isAvailable();

    void setAvailable(boolean available);
}
