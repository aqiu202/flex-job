package com.github.aqiu202.sched.client.reflect.cache;

import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;

public interface ReflectCache<T> {

    ConcurrentMap<String, T> getCache();

    default T cache(String key, Supplier<T> newVal) {
        T result;
        ConcurrentMap<String, T> cache = this.getCache();
        if ((result = cache.get(key)) == null) {
            result = newVal.get();
            cache.putIfAbsent(key, result);
        }
        return result;
    }

}
