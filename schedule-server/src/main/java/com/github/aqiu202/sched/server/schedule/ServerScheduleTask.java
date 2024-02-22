package com.github.aqiu202.sched.server.schedule;

import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.runtime.SimpleExecutionContext;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.task.ScheduledExecutorScheduleTask;
import com.github.aqiu202.sched.server.job.ServerJob;

import java.time.ZonedDateTime;
import java.util.concurrent.ExecutorService;

public class ServerScheduleTask extends ScheduledExecutorScheduleTask<Object> {

    public ServerScheduleTask(ServerJob job, TaskParameters parameters, ExecutorService executor) {
        super(job, parameters, executor);
    }

    public ServerScheduleTask(String taskId, ServerJob job, TaskParameters parameters, ExecutorService executor) {
        super(taskId, job, parameters, executor);
    }

    @Override
    public ServerJob getJob() {
        return (ServerJob) super.getJob();
    }

    @Override
    public void setParameters(TaskParameters parameters) {
        super.setParameters(parameters);
        this.getTaskContextFromTaskFunction().setTaskParameters(parameters);
    }

    /**
     * 从ServerTaskFunction获取TaskContext
     * @return TaskContext
     */
    protected TaskContext getTaskContextFromTaskFunction() {
        return this.getJob().getFunction().getTaskContext();
    }

    @Override
    public ExecutionContext buildContext(TaskParameters params, ZonedDateTime executionTime) {
        return new SimpleExecutionContext(this.getTaskContextFromTaskFunction(), params, executionTime);
    }
}
