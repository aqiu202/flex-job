package com.github.aqiu202.sched.client;

import com.github.aqiu202.sched.client.codec.ClientProtocolCodec;
import com.github.aqiu202.sched.client.codec.OperationToMessageEncoder;
import com.github.aqiu202.sched.client.handler.*;
import com.github.aqiu202.sched.client.job.ExecutingTasks;
import com.github.aqiu202.sched.client.tcp.OperationResultFuture;
import com.github.aqiu202.sched.client.tcp.OperationResultFutureMap;
import com.github.aqiu202.sched.core.client.AbstractScheduleJobClient;
import com.github.aqiu202.sched.core.client.ScheduleJobClient;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.key.JobKey;
import com.github.aqiu202.sched.core.schedule.ExecutorOnceScheduler;
import com.github.aqiu202.sched.core.schedule.OnceScheduler;
import com.github.aqiu202.sched.core.schedule.ScheduleTaskFactory;
import com.github.aqiu202.sched.core.schedule.Task;
import com.github.aqiu202.sched.core.server.ServerAddress;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.util.CollectionUtils;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.trans.codec.TcpFrameCodec;
import com.github.aqiu202.sched.trans.handler.DefaultExceptionHandler;
import com.github.aqiu202.sched.trans.handler.MessageProcessor;
import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.OperationResult;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import com.github.aqiu202.sched.trans.msg.ResponseMessage;
import com.github.aqiu202.sched.trans.msg.simple.*;
import com.github.aqiu202.sched.trans.serialize.MessageSerializerName;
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

public class ScheduleNettyClient extends AbstractScheduleJobClient implements ScheduleJobClient, ScheduleClient, MessageProcessor<ResponseMessage> {

    private static final Logger log = LoggerFactory.getLogger(ScheduleNettyClient.class);

    public ScheduleNettyClient(String name) {
        this.name = name;
    }

    public static final String DEFAULT_CLIENT_LOGGER_NAME = "SCHEDULE-CLIENT";

    private String loggerName = DEFAULT_CLIENT_LOGGER_NAME;
    private LogLevel loggerLevel = LogLevel.DEBUG;

    private final String name;

    private MessageSerializerName messageSerializerName = MessageSerializerName.JSON;

    private final List<Job<?>> jobList = new ArrayList<>();
    private final Map<String, Job<?>> jobIdMap = new HashMap<>();
    private final Map<JobKey, JobDescriptor> jobKeyMap = new HashMap<>();
    private final ExecutingTasks executingTasks = new ExecutingTasks();
    private final OperationResultFutureMap operationResultFutureMap = new OperationResultFutureMap();
    private ExecutorService jobExecutor = Executors.newFixedThreadPool(ScheduleTaskFactory.DEFAULT_WORKER_POOL_SIZE);
    private OnceScheduler onceScheduler = new ExecutorOnceScheduler();
    private JobTriggerHandler jobTriggerHandler;
    private ServerAddress serverAddress;
    private ChannelFuture channelFuture;
    private volatile boolean connected = false;
    private volatile boolean registered = false;
    private volatile boolean started = false;
    private long retryDelay = 10_000L;

    @Override
    public String getName() {
        return this.name;
    }

    public MessageSerializerName getMessageSerializerName() {
        return messageSerializerName;
    }

    public void setMessageSerializerName(MessageSerializerName messageSerializerName) {
        this.messageSerializerName = messageSerializerName;
    }

    @Override
    public String getLoggerName() {
        return loggerName;
    }

    public void setLoggerName(String loggerName) {
        this.loggerName = loggerName;
    }

    @Override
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

    public void addInitializedTasks(Collection<Task<?>> tasks) {
        for (Task<?> task : tasks) {
            this.addInitializedTask(task);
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

    protected void initializeTasks() {
        List<TaskDescriptor> initializedTasks = this.getInitializedTasks();
        if (CollectionUtils.isEmpty(initializedTasks)) {
            return;
        }
        InitializeTasksOperation ito = new InitializeTasksOperation();
        for (TaskDescriptor initializedTask : initializedTasks) {
            JobDescriptor jobDescriptor = initializedTask.getJob();
            // 从缓存中查找已与服务端确认的job信息（包含id）
            JobDescriptor jd = this.jobKeyMap.get(JobKey.from(jobDescriptor.getKey()));
            ito.addInitializeTask(new InitializeTask(jd.getId(), initializedTask.getTrigger(), initializedTask.getParam()));
        }
        this.sendOnewayMessage(ito);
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

    @Override
    public void processRemove(ChannelHandlerContext ctx) {
        log.info("与服务端断开连接，将在{}秒后尝试进行重新连接", this.getRetryDelay() / 1000);
        this.connected = false;
        this.registered = false;
        try {
            Thread.currentThread().join(this.getRetryDelay());
        } catch (InterruptedException ex) {
            throw new RuntimeException(ex);
        }
        if (this.serverAddress != null) {
            this.connect(this.serverAddress);
        }
    }

    private void start() {
        if (started) {
            return;
        }
        this.started = true;
        this.listenShutdown();
    }

    @Override
    public void doConnect(ServerAddress serverAddress) {
        if (this.connected) {
            return;
        }
        this.connected = true;
        this.serverAddress = serverAddress;
        this.connectTcpServer();
    }

    private void connectTcpServer() {
        this.start();
        ServerAddress serverAddress = this.serverAddress;
        String host = serverAddress.getHost();
        int port = serverAddress.getPort();
        byte serializerMode = this.getMessageSerializerName().getValue();
        //客户端需要一个事件循环组
        EventLoopGroup group = new NioEventLoopGroup(new DefaultThreadFactory("tcp-worker"));
        try {
            //创建客户端启动对象
            //注意客户端使用的不是ServerBootstrap而是Bootstrap
            Bootstrap bootstrap = new Bootstrap();
            //设置相关参数
            bootstrap.group(group) //设置线程组
                    .channel(NioSocketChannel.class) // 使用NioSocketChannel作为客户端的通道实现
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) throws Exception {
                            //加入处理器
                            ch.pipeline().addLast(
                                    new DefaultExceptionHandler(),
                                    new ClientIdleHandler(),
                                    new TcpFrameCodec(),
                                    new ClientProtocolCodec(),
                                    new ClientKeepaliveHandler(ScheduleNettyClient.this.getName(), serializerMode),
                                    new OperationToMessageEncoder(serializerMode),
                                    new ResponseDispatcherHandler(ScheduleNettyClient.this.operationResultFutureMap,
                                            ScheduleNettyClient.this),
                                    ScheduleNettyClient.this.createLoggerHandler()
                            );
                        }
                    });

            log.info("客户端正在尝试连接服务端...");
            //启动客户端去连接服务器端
            ChannelFuture cf = bootstrap.connect(host, port).sync();
            log.info("连接服务端成功！");
            this.channelFuture = cf;
            this.register();
            //对通道关闭进行监听
            cf.channel().closeFuture().sync();
        } catch (InterruptedException ignored) {
        } catch (Exception e) {
            log.info("连接服务端失败，请确认服务端是否开启或者网络是否正常", e);
        } finally {
            group.shutdownGracefully();
        }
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
        if (this.channelFuture != null) {
            this.unregister();
            Channel channel = this.channelFuture.channel();
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
            this.channelFuture = null;
        }
    }


}
