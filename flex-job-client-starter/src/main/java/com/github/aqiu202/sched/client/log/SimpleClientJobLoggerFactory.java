package com.github.aqiu202.sched.client.log;

import com.github.aqiu202.sched.client.ScheduleJobClient;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;

public class SimpleClientJobLoggerFactory implements ClientJobLoggerFactory {

    private final ScheduleJobClient client;

    public SimpleClientJobLoggerFactory(ScheduleJobClient client) {
        this.client = client;
    }

    @Override
    public ClientJobLogger create(ExecutionContext context) {
        return new SimpleClientJobLogger(client, context);
    }
}
