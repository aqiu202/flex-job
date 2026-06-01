package com.github.aqiu202.sched.client.job;

import com.github.aqiu202.flex.util.reflect.invoke.MethodInvoker;
import com.github.aqiu202.flex.util.reflect.invoke.NativeMethodInvoker;
import com.github.aqiu202.sched.client.anno.Retry;
import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.client.retry.RetryAnnotationJobFunction;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobFunction;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.retry.SimpleRetrievableJobFunction;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;

import java.lang.reflect.Method;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public class AnnotationJob<T> implements Job<T> {

    private final Method method;
    private final Class<T> returnType;
    private final JobKey key;
    private final ScheduledJob scheduledJob;
    private final MethodInvoker methodInvoker;

    public AnnotationJob(Method method, Class<T> returnType, ScheduledJob scheduledJob, JobKey jobKey, MethodInvokerFactory mif) {
        this.method = method;
        this.returnType = returnType;
        this.scheduledJob = scheduledJob;
        this.key = jobKey;
        this.methodInvoker = mif.createMethodInvoker(method);
    }

    @Override
    public JobKey getKey() {
        return this.key;
    }

    public Class<T> getReturnType() {
        return returnType;
    }

    @Override
    public JobFunction<T> getFunction() {
        Object[] args = new Object[this.method.getParameterCount()];
        JobFunction<T> function = (param) -> {
            Class<?>[] parameterTypes = this.method.getParameterTypes();
            for (int i = 0; i < parameterTypes.length; i++) {
                if (ExecutionContext.class.isAssignableFrom(parameterTypes[i])) {
                    args[i] = param;
                }
            }
            return (T) this.methodInvoker.invoke(null, args);
        };
        Retry retry = this.method.getAnnotation(Retry.class);
        JobFunction<T> result;
        int retryTimes;
        ScheduledJob scheduledJob = this.scheduledJob;
        if (Objects.nonNull(retry) && retry.value() > 0) {
            result = new RetryAnnotationJobFunction<>(function, retry);
        } else if (scheduledJob.enableRetry() && (retryTimes = scheduledJob.retryTimes()) > 0) {
            SimpleRetrievableJobFunction<T> srf = new SimpleRetrievableJobFunction<>(function, retryTimes);
            srf.setTryDelay(scheduledJob.retryDelay());
            result = srf;
        } else {
            result = function;
        }
        return result;
    }

    @Override
    public String getDescription() {
        return this.scheduledJob.description();
    }

    @Override
    public void onBeforeHook(Function<Object, Boolean> beforeHook) {

    }

    @Override
    public Function<Object, Boolean> getBeforeHook() {
        return null;
    }

    @Override
    public void onAfterHook(Consumer<T> afterHook) {

    }

    @Override
    public Consumer<T> getAfterHook() {
        return null;
    }
}
