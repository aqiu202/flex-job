package com.github.aqiu202.sched.core.task;

import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.runtime.TaskParameters;

public interface TaskContext {

    String getTaskId();

    TaskParameters getTaskParameters();

    void setTaskParameters(TaskParameters parameters);

    JobDescriptor getJob();
}
