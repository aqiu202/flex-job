package com.github.aqiu202.sched.server.data;

import java.util.HashMap;
import java.util.Map;

public class ObjectChecker<T> {

    private final Map<T, Boolean> objectMap = new HashMap<>();
    private static final boolean DEFAULT_VALUE = true;

    public boolean tryPut(T object) {
        synchronized (this.objectMap) {
            if (this.objectMap.containsKey(object)) {
                return false;
            }
            this.objectMap.put(object, DEFAULT_VALUE);
            return true;
        }
    }

    public void remove(T object) {
        synchronized (this.objectMap) {
            this.objectMap.remove(object);
        }
    }

    public void clear() {
        this.objectMap.clear();
    }
}
