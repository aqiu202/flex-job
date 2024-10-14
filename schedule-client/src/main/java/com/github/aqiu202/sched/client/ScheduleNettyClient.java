package com.github.aqiu202.sched.client;

import com.github.aqiu202.flex.client.SimpleFlexClient;
import com.github.aqiu202.flex.core.prop.FlexClientConfiguration;
import com.github.aqiu202.sched.client.handler.*;
import com.github.aqiu202.sched.client.job.ExecutingTasks;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.schedule.ExecutorOnceScheduler;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.trans.msg.*;
import com.github.aqiu202.sched.trans.server.ServerAddress;
import com.github.aqiu202.sched.util.CollectionUtils;
import com.github.aqiu202.sched.util.StringUtils;
import com.github.aqiu202.sched.trans.codec.TcpFrameCodec;
import com.github.aqiu202.sched.trans.handler.DefaultExceptionHandler;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.util.concurrent.DefaultThreadFactory;
import io.netty.util.concurrent.Promise;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ScheduleNettyClient extends SimpleFlexClient {

    private static final Logger log = LoggerFactory.getLogger(ScheduleNettyClient.class);

    public ScheduleNettyClient(FlexClientConfiguration configuration) {
        super(configuration);
    }

    public static final String DEFAULT_CLIENT_LOGGER_NAME = "SCHEDULE-CLIENT";

    private String loggerName = DEFAULT_CLIENT_LOGGER_NAME;
    private LogLevel loggerLevel = LogLevel.DEBUG;

    private final List<Job<?>> jobList = new ArrayList<>();
    private final Map<String, Job<?>> jobIdMap = new HashMap<>();
    private final Map<JobKey, JobDescriptor> jobKeyMap = new HashMap<>();
    private final ExecutingTasks executingTasks = new ExecutingTasks();
    private ExecutorService jobExecutor = Executors.newFixedThreadPool(ScheduleTaskFactory.DEFAULT_WORKER_POOL_SIZE);
    private OnceScheduler onceScheduler = new ExecutorOnceScheduler();
    private JobTriggerHandler jobTriggerHandler;
    private ServerAddress serverAddress;
    private volatile boolean connected = false;
    private volatile boolean registered = false;
    private long retryDelay = 10_000L;

    public String getLoggerName() {
        return loggerName;
    }

    public void setLoggerName(String loggerName) {
        this.loggerName = loggerName;
    }

    public LogLevel getLoggerLevel() {
        return loggerLevel;
    }

    public void setLoggerLevel(LogLevel loggerLevel) {
        this.loggerLevel = loggerLevel;
    }

    public ExecutorService getJobExecutor() {
        return jobExecutor;
    }

    public void setJobExecutor(ExecutorService jobExecutor) {
        this.jobExecutor = jobExecutor;
    }

    public OnceScheduler getOnceScheduler() {
        return onceScheduler;
    }

    public void setOnceScheduler(OnceScheduler onceScheduler) {
        this.onceScheduler = onceScheduler;
    }

    public JobTriggerHandler getJobTriggerHandler() {
        return jobTriggerHandler;
    }

    public void setJobTriggerHandler(JobTriggerHandler jobTriggerHandler) {
        this.jobTriggerHandler = jobTriggerHandler;
    }

    public void addJobs(Collection<Job<?>> jobs) {
        if (this.registered) {
            throw new UnsupportedOperationException("已经注册到服务端后不能再动态添加任务");
        }
        this.addScheduleJobs(jobs);
    }

    private void addScheduleJobs(Collection<Job<?>> scheduleJobs) {
        for (Job<?> job : scheduleJobs) {
            this.addJob(job);
        }
    }

    @Override
    public JobDescriptor addJob(Job<?> job) {
        this.jobList.add(job);
        JobDescriptor descriptor = job.toDescriptor();
        this.jobKeyMap.put(job.getKey(), descriptor);
        this.jobs.add(descriptor);
        return descriptor;
    }

    public void clearJobs() {
        this.jobs.clear();
        this.jobList.clear();
    }

    protected void confirmWithServer() {
        this.sendOnewayMessage(new ConfirmOperation());
    }

    @Override
    public void processMessage(ChannelHandlerContext ctx, ResponseMessage msg) {
        OperationResult body = msg.getBody();
        if (body instanceof RegisterOperationResult) {
            RegisterOperationResult ror = (RegisterOperationResult) body;
            List<JobDescriptor> serverTaskDescriptors = ror.getServerJobDescriptors();
            for (JobDescriptor sjd : serverTaskDescriptors) {
                for (Job<?> job : this.jobList) {
                    if (job.matched(sjd)) {
                        String jobId = sjd.getId();
                        this.jobIdMap.put(sjd.getId(), job);
                        JobDescriptor jd = this.jobKeyMap.get(job.getKey());
                        if (jd != null) {
                            jd.setId(jobId);
                        }
                        break;
                    }
                }
            }
            this.confirmWithServer();
            this.initializeTasks();
        } else if (body instanceof TriggerOperationResult) {
            TriggerOperationResult tor = (TriggerOperationResult) body;
            String jobId = tor.getJobId();
            if (StringUtils.isNotBlank(jobId)) {
                Job<?> job = this.jobIdMap.get(jobId);
                if (this.jobTriggerHandler == null) {
                    this.jobTriggerHandler = this.buildJobTriggerHandler();
                }
                this.jobTriggerHandler.handle(tor, job, ctx, msg, executingTasks);
            }
        }
    }

    protected JobTriggerHandler buildJobTriggerHandler() {
        return new SimpleJobTriggerHandler(this.getJobExecutor(), this.getOnceScheduler());
    }


    protected LoggingHandler createLoggerHandler() {
        return new LoggingHandler(this.getLoggerName(), this.getLoggerLevel());
    }

    protected void register() {
        if (this.registered) {
            return;
        }
        this.registered = true;
        RegisterOperation registerMessage = new RegisterOperation(this);
        OperationResult operationResult = this.sendMessage(registerMessage);
        log.debug("客户端注册--调用服务端返回结果：{}", operationResult);
    }

    protected ClientDescriptor toDescriptor() {
        ClientDescriptor clientDescriptor = new ClientDescriptor();
        clientDescriptor.setName(this.getName());
        clientDescriptor.setJobs(this);
    }

    protected void unregister() {
        if (!this.registered) {
            return;
        }
        this.registered = false;
        UnregisterOperation unregisterOperation = new UnregisterOperation()
                .setClientName(this.getName());
        // 客户端关闭时将未执行的任务通知服务端
        Map<String, TriggerOperationResult> unExecutedTasks = this.executingTasks.getTasks();
        if (CollectionUtils.isNotEmpty(unExecutedTasks)) {
            unregisterOperation.setUnExecutedTasks(new ArrayList<>(unExecutedTasks.values()));
        }
        OperationResult operationResult = this.sendMessage(unregisterOperation);
        log.debug("客户端注销--调用服务端返回结果：{}", operationResult);
    }

    public OperationResult sendMessage(Operation operation) {
        if (this.channelFuture != null) {
            long streamId = System.currentTimeMillis();
            RequestMessage requestMessage = new RequestMessage(streamId, operation,
                    this.getMessageSerializerName().getValue());
            Promise<OperationResult> operationResultFuture = new OperationResultFuture();
            this.operationResultFutureMap.add(requestMessage.getHeader().uniqueKey(), operationResultFuture);
            this.channelFuture.channel().writeAndFlush(requestMessage);
            try {
                return operationResultFuture.get();
            } catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException(e);
            }
        }
        return null;
    }

    public void sendOnewayMessage(Operation operation) {
        if (this.channelFuture != null) {
            long streamId = System.currentTimeMillis();
            RequestMessage requestMessage = new RequestMessage(streamId, operation,
                    this.getMessageSerializerName().getValue());
            this.channelFuture.channel().writeAndFlush(requestMessage);
        }
    }

    public long getRetryDelay() {
        return retryDelay;
    }

    public void setRetryDelay(long retryDelay) {
        this.retryDelay = retryDelay;
    }

    @Override
    public void shutdown() {
        log.warn("ScheduleJob客户端正在停止...");
        super.shutdown();
    }


}
