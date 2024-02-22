package com.github.aqiu202.sched.trans.msg;

import io.netty.util.concurrent.Promise;

import java.util.concurrent.ConcurrentMap;

public interface FutureMap<K, V> {

    default void add(K key, Promise<V> value) {
        this.getFutures().put(key, value);
    }

    default void set(K key, V value) {
        ConcurrentMap<K, Promise<V>> futures = this.getFutures();
        Promise<V> future = futures.get(key);
        if (future != null) {
            future.setSuccess(value);
            futures.remove(key);
        }
    }

    ConcurrentMap<K, Promise<V>> getFutures();
}
