package com.github.aqiu202.sched.core.job;

import com.github.aqiu202.sched.core.task.TaskContext;

public interface ServerTaskFunction extends JobFunction<Object> {

    TaskContext getTaskContext();
}
