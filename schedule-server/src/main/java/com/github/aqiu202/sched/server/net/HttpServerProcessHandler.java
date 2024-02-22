package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.core.util.JacksonUtils;
import com.github.aqiu202.sched.core.util.ReflectionUtils;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.server.handler.NettyWebApplication;
import com.github.aqiu202.sched.server.http.*;
import com.github.aqiu202.sched.server.http.method.EndpointInvoker;
import com.github.aqiu202.sched.server.http.method.SimpleEndpointInvoker;
import com.github.aqiu202.sched.server.http.path.*;
import com.github.aqiu202.sched.server.http.*;
import com.github.aqiu202.sched.server.http.path.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

@ChannelHandler.Sharable
public class HttpServerProcessHandler extends ChannelInboundHandlerAdapter {

    private static final Logger log = LoggerFactory.getLogger(HttpServerProcessHandler.class);
    private final RootHttpRequestDispatcher rootHttpRequestDispatcher;
    private static final ResourceReader resourceReader = new ResourceReader();

    private static final ExecutorService workerExecutor = Executors.newFixedThreadPool(100);

    private static final String File_URL_PREFIX = "public";

    private final NettyWebApplication application;
    private final SseSessionContext sseSessionContext;
    private final EndpointInvoker endpointInvoker = new SimpleEndpointInvoker();
    private final PathParameterResolver parameterResolver = new SimplePathParameterResolver();

    public HttpServerProcessHandler(String contextPath, NettyWebApplication application, SseSessionContext sseSessionContext) {
        this.rootHttpRequestDispatcher = new RootHttpRequestDispatcher(contextPath);
        this.application = application;
        this.sseSessionContext = sseSessionContext;
        this.initHandlers();
    }

    public void initHandlers() {
        this.initScannedHandlers();
        this.initFileHandlers();
    }

    public void initScannedHandlers() {
        Set<Object> instances = this.application.getContext().findAllObject();
        for (Object instance : instances) {
            Class<?> handlerType = instance.getClass();
            String prefix = "";
            if (ReflectionUtils.hasAnnotation(handlerType, Path.class)) {
                Path path = ReflectionUtils.findAnnotation(handlerType, Path.class);
                if (StringUtils.isNotBlank(path.value())) {
                    prefix = PathUtils.handlerPath(path.value());
                }
            }
            List<Method> methods = ReflectionUtils.getAllMethod(handlerType)
                    .stream().filter(method ->
                            ReflectionUtils.hasAnnotation(method, Path.class)
                    ).collect(Collectors.toList());
            for (Method method : methods) {
                Path path = ReflectionUtils.findAnnotation(method, Path.class);
                String uri = prefix + PathUtils.handlerPath(path.value());
                HttpPath httpPath = this.buildHttpPath(uri);
                List<HttpMethod> httpMethods = new ArrayList<>();
                if (ReflectionUtils.isAnnotationPresent(method, GET.class)) {
                    httpMethods.add(HttpMethod.GET);
                }
                if (ReflectionUtils.isAnnotationPresent(method, POST.class)) {
                    httpMethods.add(HttpMethod.POST);
                }
                if (ReflectionUtils.isAnnotationPresent(method, PUT.class)) {
                    httpMethods.add(HttpMethod.PUT);
                }
                if (ReflectionUtils.isAnnotationPresent(method, PATCH.class)) {
                    httpMethods.add(HttpMethod.PATCH);
                }
                if (ReflectionUtils.isAnnotationPresent(method, DELETE.class)) {
                    httpMethods.add(HttpMethod.DELETE);
                }
                javax.ws.rs.HttpMethod hm;
                if ((hm = ReflectionUtils.findAnnotation(method, javax.ws.rs.HttpMethod.class)) != null) {
                    httpMethods.add(HttpMethod.valueOf(hm.value()));
                }
                Function<ReadableHttpRequest, Object> fun = (request) ->
                        this.endpointInvoker.invoke(httpPath, request, method, instance);
                HttpRequestProcessor processor;

//                Produces produces = ReflectionUtils.findAnnotation(method, Produces.class);
                Consumes consumes = ReflectionUtils.findAnnotation(method, Consumes.class);
                if (consumes != null) {
                    String[] mediaTypes = consumes.value();
                    for (String mediaTypeStr : mediaTypes) {
                        MediaType mediaType = MediaTypeUtils.resolveMediaType(mediaTypeStr);
                        if (MediaType.APPLICATION_JSON_TYPE.isCompatible(mediaType)) {
                            processor = (JsonRequestProcessor) fun::apply;
                        } else if (MediaType.TEXT_PLAIN_TYPE.isCompatible(mediaType)) {
                            processor = (TextRequestProcessor) fun::apply;
                        } else if (MediaType.SERVER_SENT_EVENTS_TYPE.isCompatible(mediaType)) {
                            processor = (SseRequestProcessor) fun::apply;
                        } else if (MediaType.TEXT_HTML_TYPE.isCompatible(mediaType)
                                || MediaType.APPLICATION_OCTET_STREAM_TYPE.isCompatible(mediaType)) {
                            processor = (FileRequestProcessor) request -> {
                                Object result = fun.apply(request);
                                if (result instanceof ByteBuf) {
                                    return ((ByteBuf) result);
                                }
                                return null;
                            };
                        } else {
                            processor = (JsonRequestProcessor) fun::apply;
                        }

                        this.rootHttpRequestDispatcher.addMediaHttpRequestHandler(httpPath,
                                httpMethods,
                                new SimpleHttpRequestHandler(httpPath, mediaType, processor));
                    }
                } else {
                    processor = (JsonRequestProcessor) fun::apply;
                    MediaHttpRequestHandler mhr = new SimpleHttpRequestHandler(
                            httpPath,
                            MediaType.APPLICATION_JSON_TYPE,
                            processor);
                    this.rootHttpRequestDispatcher.addMediaHttpRequestHandler(httpPath, httpMethods, mhr);
                }

            }
        }
    }

    public HttpPath buildHttpPath(String path) {
        List<PathParameter> pathParameters = this.parameterResolver.resolveParameters(path);
        return new SimpleHttpPath(path, pathParameters);
    }

    public void initFileHandlers() {
        HttpPath allPath = new SimpleHttpPath(SimplePathMatcher.ALL, null);
        MediaHttpRequestHandler fileRequestHandler = new SimpleHttpRequestHandler(
                allPath,
                MediaType.WILDCARD_TYPE,
                (FileRequestProcessor) request -> {
                    String path = request.getRelativePath();
                    // 默认访问任务管理页面
                    if ("/".equals(path)) {
                        path += "tasks";
                    }
                    if (!path.contains(".")) {
                        path += "." + FileRequestProcessor.DEFAULT_TYPE;
                    }
                    return resourceReader.readResource(File_URL_PREFIX + path);
                });
        this.rootHttpRequestDispatcher.addMediaHttpRequestHandler(allPath, HttpMethod.GET, fileRequestHandler);
    }


    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (msg instanceof FullHttpRequest) {
            FullHttpRequest request = (FullHttpRequest) msg;
            workerExecutor.submit(() -> this.processRequest(ctx, request));
        }
    }

    protected void processRequest(ChannelHandlerContext ctx, FullHttpRequest request) {
        HttpResponse response;
        try {
            response = this.rootHttpRequestDispatcher.dispatchRequest(ctx, request);
        } catch (Throwable e) {
            String errMsg = e instanceof NullPointerException ? "空指针异常" : e.getMessage();
            // TODO 异常处理待优化
            response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK,
                    Unpooled.copiedBuffer(JacksonUtils.toBytes(new HashMap<String, Object>() {{
                        put("error", errMsg);
                    }})));
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, "application/json; charset=UTF-8");
            log.error("发生异常：", e);
        }
        if (response != null) {
            if (response instanceof FullHttpResponse) {
                FullHttpResponse fullHttpResponse = (FullHttpResponse) response;
                fullHttpResponse.headers().set(HttpHeaderNames.CONTENT_LENGTH,
                        fullHttpResponse.content().readableBytes());
                ctx.writeAndFlush(response).addListener(ChannelFutureListener.CLOSE);
            } else {
                ctx.writeAndFlush(response);
            }
        }
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        this.sseSessionContext.removeSession(ctx);
    }
}
