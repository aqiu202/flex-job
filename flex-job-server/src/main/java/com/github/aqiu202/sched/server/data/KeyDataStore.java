package com.github.aqiu202.sched.server.data;

public interface KeyDataStore<K,V> {

    boolean exists(K key);

    V findByKey(K key);
}
