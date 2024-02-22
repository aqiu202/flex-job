package com.github.aqiu202.sched.core.util;

import java.util.Collection;
import java.util.Map;

public abstract class CollectionUtils {

    public static boolean isEmpty(Collection<?> target) {
        return target == null || target.isEmpty();
    }

    public static boolean isEmpty(Map<?, ?> target) {
        return target == null || target.isEmpty();
    }

    public static boolean isNotEmpty(Collection<?> target) {
        return !isEmpty(target);
    }

    public static boolean isNotEmpty(Map<?, ?> target) {
        return !isEmpty(target);
    }
}
