package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;

public class ExecutionContextHolder {

    private static final ThreadLocal<ExecutionContext> contexts = new InheritableThreadLocal<>();

    public static void set(ExecutionContext context) {
        contexts.set(context);
    }

    public static ExecutionContext get() {
        return contexts.get();
    }

    public static void remove() {
        contexts.remove();
    }

}
