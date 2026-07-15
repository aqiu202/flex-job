package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.key.JobKey;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public interface Job<T> {

    JobKey getKey();

    JobFunction<T> getFunction();

    String getDescription();

    default JobFunction<T> getResolvedFunction() {
        return (param) -> {
            Function<Object, Boolean> beforeCall = this.getBeforeHook();
            boolean call = true;
            if (beforeCall != null) {
                call = beforeCall.apply(param);
            }
            if (call) {
                JobFunction<T> function = this.getFunction();
                if (function != null) {
                    T result;
                    try {
                        result = function.apply(param);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    Consumer<T> afterCall = this.getAfterHook();
                    if (afterCall != null) {
                        afterCall.accept(result);
                    }
                    return result;
                }
            }
            return null;
        };
    }


    void onBeforeHook(Function<Object, Boolean> beforeHook);

    Function<Object, Boolean> getBeforeHook();

    void onAfterHook(Consumer<T> afterHook);

    Consumer<T> getAfterHook();

    default JobDescriptor toDescriptor() {
        return new JobDescriptor(this);
    }

    default boolean matched(@Nonnull JobDescriptor jobDescriptor) {
        return Objects.equals(this.getKey(), JobKey.from(jobDescriptor.getKey()));
    }
}
