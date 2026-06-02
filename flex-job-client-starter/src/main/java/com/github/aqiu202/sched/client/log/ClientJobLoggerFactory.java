package com.github.aqiu202.sched.client.log;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;

public interface ClientJobLoggerFactory {

    ClientJobLogger create(ExecutionContext context);
}
