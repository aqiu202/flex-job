package com.github.aqiu202.sched.core.scan;

import java.util.Collection;

@FunctionalInterface
public interface ClassResourceParser {

    String CLASS_PREFIX = ".class";
    int CLASS_PREFIX_LENGTH = CLASS_PREFIX.length();

    Collection<String> parse(ScanResourceItem input);

    default String resourceProtocol() {
        return "jar";
    }
}
