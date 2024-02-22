package com.github.aqiu202.sched.core.scan;

import java.net.URL;

public interface ScanResourceItem {
    URL getResource();

    String getBasePackage();

    default boolean isRecursive() {
        return true;
    }
}
