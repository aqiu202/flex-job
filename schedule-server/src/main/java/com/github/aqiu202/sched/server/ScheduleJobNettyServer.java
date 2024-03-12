package com.github.aqiu202.sched.server;

import com.github.aqiu202.sched.server.adapter.CustomTcpProtocolAdapter;
import com.github.aqiu202.sched.server.adapter.HttpProtocolAdapter;
import com.github.aqiu202.sched.server.adapter.ProtocolAdapter;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.handler.NettyWebApplication;
import com.github.aqiu202.sched.server.http.SseSessionContext;
import com.github.aqiu202.sched.server.ioc.InjectContext;
import com.github.aqiu202.sched.server.ioc.SimpleInjectContext;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.manage.GroupTaskManager;
import com.github.aqiu202.sched.server.manage.ServerWorker;
import com.github.aqiu202.sched.server.net.CustomPortUnificationServerHandler;
import com.github.aqiu202.sched.server.net.HttpServerProcessHandler;
import com.github.aqiu202.sched.server.net.SseSessionRequestOperationHandler;
import com.github.aqiu202.sched.server.task.TaskManager;
import com.github.aqiu202.sched.trans.handler.DefaultExceptionHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.util.concurrent.DefaultThreadFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import java.time.Duration;

public class ScheduleJobNettyServer implements ScheduleServer {

    private static final Logger log = LoggerFactory.getLogger(ScheduleJobNettyServer.class);

    public static final String DEFAULT_SERVER_LOGGER_NAME = "SCHEDULE-SERVER";

    private LogLevel loggerLevel = LogLevel.DEBUG;

    private String loggerName = DEFAULT_SERVER_LOGGER_NAME;

    public ScheduleJobNettyServer() {
        this(DEFAULT_PORT);
    }

    public ScheduleJobNettyServer(int port) {
        this.bind(port);
    }

    private int port;
    private volatile boolean started = false;

    private SseSessionContext sseSessionContext;

    private ChannelFuture channelFuture;

    protected ServerWorker serverWorker;

    public void setServerWorker(ServerWorker serverWorker) {
        if (this.started) {
            throw new RuntimeException("已经启动的服务无法更新ServerWorker");
        }
        this.serverWorker = serverWorker;
    }

    @Nonnull
    public ServerWorker getServerWorker() {
        return serverWorker;
    }

    @Override
    public void bind(int port) {
        this.port = port;
    }

    public int getPort() {
        return port;
    }

    @Override
    public void doStart() {
        if (this.started) {
            return;
        }
        this.started = true;
        this.listenShutdown();
        this.startServer();
    }

    protected ProtocolAdapter buildTcpProtocolAdapter(ServerWorker serverWorker) {
        return new CustomTcpProtocolAdapter(serverWorker);
    }

    protected HttpServerProcessHandler buildHttpServerProcessHandler(ServerWorker serverWorker) {
        return new HttpServerProcessHandler(serverWorker.getContextPath(), this.buildNettyWebApplication(serverWorker), this.findSseSessionContext());
    }

    protected SseSessionContext findSseSessionContext() {
        if (this.sseSessionContext == null) {
            this.sseSessionContext = new SseSessionContext();
            this.getServerWorker().addRequestHandler(new SseSessionRequestOperationHandler(this.sseSessionContext));
        }
        return this.sseSessionContext;
    }

    protected NettyWebApplication buildNettyWebApplication(ServerWorker serverWorker) {
        return new NettyWebApplication(this.buildInjectContext(serverWorker));
    }

    protected InjectContext buildInjectContext(ServerWorker serverWorker) {
        InjectContext context = new SimpleInjectContext();
        context.registerSingle(context);
        context.registerSingle(serverWorker);
        GroupTaskManager groupTaskManager = serverWorker.getGroupTaskManager();
        TaskRecordStore taskRecordStore = groupTaskManager.getTaskRecordStore();
        if (taskRecordStore != null) {
            context.registerSingle(taskRecordStore);
        }
        ClientManager clientManager = serverWorker.getClientManager();
        context.registerSingle(clientManager);
        context.registerSingle(clientManager.getClientStore());
        context.registerSingle(groupTaskManager);
        JobManager jobManager = groupTaskManager.getJobManager();
        context.registerSingle(jobManager);
        context.registerSingle(jobManager.getJobStore());
        TaskManager taskManager = groupTaskManager.getTaskManager();
        context.registerSingle(taskManager);
        context.registerSingle(taskManager.getTaskStore());
        SseSessionContext ssc = this.findSseSessionContext();
        context.registerSingle(ssc);
        return context;
    }

    protected ProtocolAdapter buildHttpProtocolAdapter(ServerWorker serverWorker) {
        return new HttpProtocolAdapter(this.buildHttpServerProcessHandler(serverWorker));
    }

    private void startServer() {
        if (this.serverWorker == null) {
            log.error("ServerWorker不能为空");
            return;
        }
        ServerWorker serverWorker = this.serverWorker;
        ProtocolAdapter tcpProtocolAdapter = this.buildTcpProtocolAdapter(serverWorker);
        ProtocolAdapter httpProtocolAdapter = this.buildHttpProtocolAdapter(serverWorker);
        Duration advanceDuration = this.serverWorker.getGroupTaskManager().getSchedulerFactory().getAdvanceDuration();
        if (advanceDuration.toMillis() > 0) {
            log.info("服务器将以预派发的模式进行任务下派，下派提前周期：{}", advanceDuration);
        } else {
            log.info("服务器将以实时下派的模式进行任务下派，网络延迟较高时，任务下派也会存在较高的延迟");
        }
        // 创建两个线程组bossGroup和workerGroup, 含有的子线程NioEventLoop的个数默认为cpu核数的两倍
        // bossGroup只是处理连接请求 ,真正的和客户端业务处理，会交给workerGroup完成
        EventLoopGroup bossGroup = new NioEventLoopGroup(new DefaultThreadFactory("boss"));
        EventLoopGroup workerGroup = new NioEventLoopGroup(new DefaultThreadFactory("worker"));
        try {
            // 创建服务器端的启动对象
            ServerBootstrap bootstrap = new ServerBootstrap();
//            bootstrap.handler(new LoggingHandler(LogLevel.INFO));
            // 使用链式编程来配置参数
            bootstrap.group(bossGroup, workerGroup) //设置两个线程组
                    // 使用NioServerSocketChannel作为服务器的通道实现
                    .channel(NioServerSocketChannel.class)
                    // 初始化服务器连接队列大小，服务端处理客户端连接请求是顺序处理的,所以同一时间只能处理一个客户端连接。
                    // 多个客户端同时来的时候,服务端将不能处理的客户端连接请求放在队列中等待处理
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .option(ChannelOption.SO_REUSEADDR, true)
                    .childHandler(new ChannelInitializer<NioSocketChannel>() {//创建通道初始化对象，设置初始化参数，在 SocketChannel
                        // 建立起来之前执行

                        @Override
                        protected void initChannel(NioSocketChannel ch) throws Exception {
                            //对workerGroup的SocketChannel设置处理器
                            ch.pipeline()
                                    .addLast("ExceptionHandler", new DefaultExceptionHandler())
                                    .addLast("Log", ScheduleJobNettyServer.this.createLoggerHandler())
                                    .addLast("PortUnificationServerHandler",
                                            new CustomPortUnificationServerHandler(tcpProtocolAdapter, httpProtocolAdapter));
                        }

                    });
            log.info("调度服务端正在启动...");
            // 绑定一个端口并且同步, 生成了一个ChannelFuture异步对象，通过isDone()等方法可以判断异步事件的执行情况
            // 启动服务器(并绑定端口)，bind是异步操作，sync方法是等待异步操作执行完毕
            int port = this.getPort();
            ChannelFuture cf = bootstrap.bind(port).sync();
            this.channelFuture = cf;
            log.info("调度服务端启动成功，占用端口 {}：(tcp and http with context-path [{}]) ", port, this.serverWorker.getContextPath());
            // 等待服务端监听端口关闭，closeFuture是异步操作
            // 通过sync方法同步等待通道关闭处理完毕，这里会阻塞等待通道关闭完成，内部调用的是Object的wait()方法
            cf.channel().closeFuture().sync();
        } catch (InterruptedException ignored) {

        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    protected LoggingHandler createLoggerHandler() {
        return new LoggingHandler(this.getLoggerName(), this.getLoggerLevel());
    }

    @Override
    public void shutdown() {
        log.warn("ScheduleJob服务端正在停止...");
        GroupTaskManager gtm = this.serverWorker.getGroupTaskManager();
        gtm.inactiveAllTasks();
        gtm.inactiveAllJobs();
        if (this.channelFuture != null) {
            Channel channel = this.channelFuture.channel();
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
            this.channelFuture = null;
        }
    }

    @Override
    public LogLevel getLoggerLevel() {
        return this.loggerLevel;
    }

    @Override
    public String getLoggerName() {
        return this.loggerName;
    }

    public void setLoggerLevel(LogLevel loggerLevel) {
        this.loggerLevel = loggerLevel;
    }

    public void setLoggerName(String loggerName) {
        this.loggerName = loggerName;
    }
}
