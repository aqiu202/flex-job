package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class SimpleJob extends SimpleTypeJob<Object> {

    public SimpleJob(JobKey key, JobFunction<Object> function) {
        this(key, function, null);
    }

    public SimpleJob(JobKey key, JobFunction<Object> function, String description) {
        super(key, function, description);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private JobKey key;
        private JobFunction<Object> function;
        private String description;

        public Builder key(JobKey key) {
            this.key = key;
            return this;
        }

        public Builder key(String keyName) {
            this.key = JobKey.builder().name(keyName).build();
            return this;
        }

        public Builder key(String keyName, String groupName) {
            this.key = JobKey.builder().name(keyName).group(groupName).build();
            return this;
        }

        public Builder function(JobFunction<Object> function) {
            this.function = function;
            return this;
        }

        public Builder consumer(Consumer<ExecutionContext> consumer) {
            this.function = new ConsumeFunction(consumer);
            return this;
        }

        public Builder callable(Callable<Object> callable) {
            this.function = new ResultFunction<>(callable);
            return this;
        }

        public Builder runnable(Runnable runnable) {
            this.function = new VoidFunction(runnable);
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public SimpleJob build() {
            return new SimpleJob(this.key, this.function, this.description);
        }
    }
}
