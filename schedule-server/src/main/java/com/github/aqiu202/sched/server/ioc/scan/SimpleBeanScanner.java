package com.github.aqiu202.sched.server.ioc.scan;

import com.github.aqiu202.sched.core.scan.ClassScanner;
import com.github.aqiu202.sched.core.util.ReflectionUtils;

import javax.annotation.ManagedBean;
import javax.inject.Named;
import java.util.Set;

public class SimpleBeanScanner implements BeanScanner {

    private final ClassScanner classScanner;
    public SimpleBeanScanner() {
        this.classScanner = new ClassScanner();
        this.classScanner.getClassFilters().addFilter(
                c -> ReflectionUtils.hasAnnotation(c, Named.class, ManagedBean.class)
        );
    }

    public Set<Class<?>> scanBeans(String packageName, boolean recursive) {
        return this.classScanner.scanClasses(packageName, recursive);
    }
}
