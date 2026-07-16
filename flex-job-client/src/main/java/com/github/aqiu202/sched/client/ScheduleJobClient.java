package com.github.aqiu202.sched.client;

import com.github.aqiu202.flex.client.SimpleFlexClient;
import com.github.aqiu202.flex.client.prop.FlexClientConfiguration;
import com.github.aqiu202.flex.core.future.FutureResult;
import com.github.aqiu202.flex.core.msg.FlexMessage;
import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.sched.client.config.ScheduleClientConfiguration;
import com.github.aqiu202.sched.client.config.ScheduleJobClientBuilder;
import com.github.aqiu202.sched.client.handler.ClientMessageHandler;
import com.github.aqiu202.sched.client.handler.JobTriggerHandler;
import com.github.aqiu202.sched.client.handler.SimpleJobTriggerHandler;
import com.github.aqiu202.sched.client.job.JobStorage;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.trans.msg.RegisterOperation;
import com.github.aqiu202.sched.trans.msg.TriggerOperation;
import com.github.aqiu202.sched.trans.msg.UnregisterOperation;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Map;

public class ScheduleJobClient extends SimpleFlexClient {

    private static final Logger log = LoggerFactory.getLogger(ScheduleJobClient.class);

    public ScheduleJobClient(ScheduleClientConfiguration configuration) {
        super(configuration);
        this.clientConfiguration = configuration;
        this.initializeProcessors();
    }

    public static final String DEFAULT_CLIENT_LOGGER_NAME = "SCHEDULE-CLIENT";

    private String id;
    private JobTriggerHandler jobTriggerHandler;
    private JobStorage jobStorage = new JobStorage();
    private volatile boolean registered = false;
    private final ScheduleClientConfiguration clientConfiguration;

    private void initializeProcessors() {
        this.addMessageHandler(new ClientMessageHandler(this));
    }

    public JobTriggerHandler getJobTriggerHandler() {
        if (jobTriggerHandler == null) {
            jobTriggerHandler = this.buildJobTriggerHandler();
        }
        return jobTriggerHandler;
    }

    public void setJobTriggerHandler(JobTriggerHandler jobTriggerHandler) {
        this.jobTriggerHandler = jobTriggerHandler;
    }

    public JobStorage getJobStorage() {
        return jobStorage;
    }

    public void setJobStorage(JobStorage jobStorage) {
        this.jobStorage = jobStorage;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public void onBeforeStart() {
        log.info("调度客户端正在连接服务...");
    }

    @Override
    public void onStarted() {
        FlexClientConfiguration configuration = this.getConfiguration();
        log.info("调度客户端连接服务端成功：{}", configuration.getServerAddress());
    }

    public JobTriggerHandler buildJobTriggerHandler() {
        return new SimpleJobTriggerHandler(this.clientConfiguration.getJobExecutor(),
                this.clientConfiguration.getOnceScheduler());
    }

    @Override
    public void processRemove(ChannelHandlerContext ctx) {
        this.unregister();
        super.processRemove(ctx);
    }

    @Override
    public void initializeAfterStarted() {
        this.register();
    }

    protected void register() {
        if (this.registered) {
            return;
        }
        this.registered = true;
        RegisterOperation registerMessage = new RegisterOperation(this.toDescriptor());
        FutureResult<FlexMessage> result = this.sendMessage(registerMessage);
        if (result != null) {
            result.onSuccess(
                    msg -> log.debug("客户端注册--调用服务端返回结果：{}", msg.getBody().resolvedContent())
            );
        }
    }

    protected ClientDescriptor toDescriptor() {
        ClientDescriptor clientDescriptor = new ClientDescriptor();
        clientDescriptor.setName(this.getName());
        clientDescriptor.setJobs(this.getJobStorage().getJobs());
        clientDescriptor.setWeight(this.clientConfiguration.getWeight());
//        clientDescriptor.setAvailable(this);
        return clientDescriptor;
    }

    protected void unregister() {
        if (!this.registered) {
            return;
        }
        this.registered = false;
        UnregisterOperation unregisterOperation = new UnregisterOperation()
                .setClientName(this.getName());
        JobTriggerHandler jobTriggerHandler = this.getJobTriggerHandler();
        // 客户端关闭时将未执行的任务通知服务端
        Map<String, TriggerOperation> unExecutedTasks = jobTriggerHandler.getExecutingTasks().getExistingTasks();
        if (CollectionUtils.isNotEmpty(unExecutedTasks)) {
            unregisterOperation.setUnExecutedTasks(new ArrayList<>(unExecutedTasks.values()));
        }
        FutureResult<FlexMessage> result = this.sendMessage(unregisterOperation);
        if (result != null) {
            result.onSuccess(
                    msg -> log.debug("客户端注销--调用服务端返回结果：{}", msg.getBody().resolvedContent())
            );
        }

    }

    @Override
    public void shutdown() {
        log.warn("ScheduleJob客户端正在停止...");
        super.shutdown();
    }

    public static ScheduleJobClientBuilder builder() {
        return new ScheduleJobClientBuilder();
    }

}
