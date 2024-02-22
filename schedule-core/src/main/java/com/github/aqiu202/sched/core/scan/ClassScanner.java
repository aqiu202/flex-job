package com.github.aqiu202.sched.core.scan;

import com.github.aqiu202.sched.core.scan.filter.AndStringFilters;
import com.github.aqiu202.sched.core.scan.filter.Filters;
import com.github.aqiu202.sched.core.scan.filter.AndClassFilters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class ClassScanner {

    private static final Logger log = LoggerFactory.getLogger(ClassScanner.class);

    private ClassLoader cl;

    private final Map<String, ClassResourceParser> classResourceParserMap = new HashMap<>();

    private Filters<String> nameFilters = new AndStringFilters();
    private Filters<Class<?>> classFilters = new AndClassFilters();

    public ClassScanner() {
        this.loadClassLoader();
        this.registerParser(new JarClassResourceParser());
        this.registerParser(new FileClassResourceParser());
    }

    public void registerParser(ClassResourceParser parser) {
        this.classResourceParserMap.putIfAbsent(parser.resourceProtocol(), parser);
    }

    public void setClassFilters(@Nonnull Filters<Class<?>> classFilters) {
        this.classFilters = classFilters;
    }

    public void setNameFilters(@Nonnull Filters<String> nameFilters) {
        this.nameFilters = nameFilters;
    }

    public Filters<String> getNameFilters() {
        return nameFilters;
    }

    public Filters<Class<?>> getClassFilters() {
        return classFilters;
    }

    public void setClassLoader(@Nonnull ClassLoader cl) {
        this.cl = cl;
    }

    private void loadClassLoader() {
        if (this.cl != null) {
            return;
        }
        ClassLoader cl = null;
        try {
            cl = Thread.currentThread().getContextClassLoader();
        } catch (Throwable ignored) {
        }
        if (cl == null) {
            try {
                cl = ClassLoader.getSystemClassLoader();
            } catch (Throwable ignored) {
            }
        }
        if (cl != null) {
            this.setClassLoader(cl);
        }
    }

    public Set<Class<?>> scanClasses(String packageName) {
        return this.scanClasses(packageName, false);
    }

    public Set<Class<?>> scanClasses(String packageName, boolean recursive) {
        Set<String> classNames = new LinkedHashSet<>();
        try {
            Enumeration<URL> resources = this.cl.getResources(packageName.replace(".", "/"));
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                String protocol = resource.getProtocol();
                ClassResourceParser parser = this.classResourceParserMap.get(protocol);
                if (parser != null) {
                    classNames.addAll(parser.parse(new SimpleScanResourceItem(resource, packageName, recursive)));
                }
            }
        } catch (Throwable e) {
            return Collections.emptySet();
        }
        return this.convertToClass(classNames);
    }

    private Set<Class<?>> convertToClass(Collection<String> classes) {
        return classes.stream()
                .filter(this::filterClassName)
                .map(this::resolveClass)
                .filter(Objects::nonNull)
                .filter(this::filterClass)
                .collect(Collectors.toCollection(LinkedHashSet::new));

    }

    private boolean filterClassName(String className) {
        return this.nameFilters.matches(className);
    }

    private boolean filterClass(Class<?> clazz) {
        return this.classFilters.matches(clazz);
    }

    private Class<?> resolveClass(String className) {
        try {
            return this.cl.loadClass(className);
        } catch (Throwable e) {
            log.warn(String.format("尝试加载Class-%s 异常", className), e);
            return null;
        }
    }
}
