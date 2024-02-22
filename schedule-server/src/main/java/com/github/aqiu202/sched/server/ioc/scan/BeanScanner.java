package com.github.aqiu202.sched.server.ioc.scan;

import java.util.Set;

public interface BeanScanner {

    Set<Class<?>> scanBeans(String packageName, boolean recursive);

    default Set<Class<?>> scanBeans(String packageName) {
        return this.scanBeans(packageName, true);
    }
}
