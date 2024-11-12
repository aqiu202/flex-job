package com.github.aqiu202.sched.server.data;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class KeyCounter<T> {

    private final Map<T, AtomicInteger> counterMap = new ConcurrentHashMap<>();

    public boolean contains(T key) {
        return this.counterMap.containsKey(key);
    }

    /**
     * 添加计数
     *
     * @param key 计数Key
     * @return 该Key是否是新增
     */
    public boolean add(T key) {
        boolean isNew;
        AtomicInteger value = this.counterMap.get(key);
        if (Objects.isNull(value)) {
            value = new AtomicInteger(0);
            this.counterMap.put(key, value);
            isNew = true;
        } else {
            isNew = false;
        }
        value.incrementAndGet();
        return isNew;
    }

    /**
     * 计数减去1
     *
     * @param key 计数Key
     * @return 该Key是否已经移除
     */
    public boolean subtract(T key) {
        AtomicInteger value = this.counterMap.get(key);
        if (Objects.nonNull(value)) {
            int count = value.decrementAndGet();
            if (count <= 0) {
                this.counterMap.remove(key);
                return true;
            }
        }
        return false;
    }

}
