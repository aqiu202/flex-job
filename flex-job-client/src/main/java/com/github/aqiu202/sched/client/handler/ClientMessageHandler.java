package com.github.aqiu202.sched.client.handler;

import com.github.aqiu202.flex.core.handler.AnnotationFlexMessageHandler;
import com.github.aqiu202.flex.core.handler.RpcHandler;
import com.github.aqiu202.flex.core.msg.MessageHandlerContext;
import com.github.aqiu202.sched.client.ScheduleJobClient;
import com.github.aqiu202.sched.client.job.JobStorage;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.trans.msg.ConfirmOperation;
import com.github.aqiu202.sched.trans.msg.RegisterOperationResult;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;
import com.github.aqiu202.sched.trans.msg.TriggerOperation;
import com.github.aqiu202.flex.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class ClientMessageHandler extends AnnotationFlexMessageHandler {

    private static final Logger log = LoggerFactory.getLogger(ClientMessageHandler.class);

    private final ScheduleJobClient client;

    public ClientMessageHandler(ScheduleJobClient client) {
        this.client = client;
    }

    @RpcHandler(RegisterOperationResult.class)
    public void onRegister(MessageHandlerContext ctx, RegisterOperationResult msg) {
        log.debug("接收到注册结果：{}", msg);
        RegisteredClientDescriptor registeredClient = msg.getRegisteredClient();
        this.client.setId(registeredClient.getId());
        List<JobDescriptor> serverTaskDescriptors = registeredClient.getJobs();
        JobStorage jobStorage = this.client.getJobStorage();
        for (JobDescriptor sjd : serverTaskDescriptors) {
            jobStorage.confirmJob(sjd);
        }
        ctx.setResultWithTraceId(new ConfirmOperation(registeredClient));
    }

    @RpcHandler(TriggerOperation.class)
    public void onTrigger(MessageHandlerContext ctx, TriggerOperation msg) {
        String jobId = msg.getJobId();
        JobStorage jobStorage = this.client.getJobStorage();
        JobTriggerHandler jobTriggerHandler = this.client.getJobTriggerHandler();
        if (StringUtils.isNotBlank(jobId)) {
            Job<?> job = jobStorage.findJobById(jobId);
            if (jobTriggerHandler != null) {
                jobTriggerHandler.handle(msg, job, ctx);
            }
        }
    }


}

