package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.task.ExecutionContextHolder;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import java.util.concurrent.Callable;

public class InputCallable<T> implements Callable<T> {

    private final ExecutionContext context;
    private final JobFunction<T> function;

    public InputCallable(ExecutionContext context, JobFunction<T> function) {
        this.context = context;
        this.function = function;
    }

    @Override
    public T call() throws Exception {
        try {
            if (this.context != null) {
                ExecutionContextHolder.set(this.context);
            }
            if (this.function != null) {
                return this.function.apply(this.context);
            }
        } finally {
            ExecutionContextHolder.remove();
        }
        return null;
    }
}
