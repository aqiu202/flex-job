package com.github.aqiu202.sched.client.parser;

import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.client.job.AnnotationJob;
import com.github.aqiu202.sched.client.job.MethodInvokerFactory;
import com.github.aqiu202.sched.client.log.ClientJobLogger;
import com.github.aqiu202.sched.client.log.ClientJobLoggerFactory;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import org.springframework.context.ApplicationContext;

import java.lang.reflect.Method;

public class SpringAnnotationJob<T> extends AnnotationJob<T> {

    public SpringAnnotationJob(Method method, Class<T> returnType, ScheduledJob scheduledJob, JobKey jobKey, SpringMethodInvokerFactory mif) {
        super(method, returnType, scheduledJob, jobKey, mif);
        this.applicationContext = mif.getApplicationContext();
    }

    private final ApplicationContext applicationContext;

    private ClientJobLoggerFactory clientJobLoggerFactory;

    protected ClientJobLoggerFactory getClientJobLoggerFactory() {
        if (this.clientJobLoggerFactory == null) {
            this.clientJobLoggerFactory = this.applicationContext.getBean(ClientJobLoggerFactory.class);
        }
        return clientJobLoggerFactory;
    }

    @Override
    protected Object resolveMethodArg(Object arg, Class<?> parameterType, ExecutionContext context) {
        if (ClientJobLogger.class.isAssignableFrom(parameterType)) {
            return this.getClientJobLoggerFactory().create(context);
        }
        return super.resolveMethodArg(arg, parameterType, context);
    }
}
