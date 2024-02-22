package com.github.aqiu202.sched.trans.http;

import com.github.aqiu202.sched.trans.server.ServerAddress;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.pool.FixedChannelPool;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.*;
import io.netty.util.concurrent.DefaultThreadFactory;
import io.netty.util.concurrent.Future;

import java.net.InetSocketAddress;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class HttpNettyClient implements HttpClient {

    private final HttpChannelPoolMap poolMap;
    private final Bootstrap bootstrap;
    private Long connectTimeoutMillis = 10000L;
    private long readTimeoutMillis = 10000;

    private final HttpResponseFutureMap httpResponseFutureMap = new HttpResponseFutureMap();

    public HttpNettyClient() {
        EventLoopGroup group = new NioEventLoopGroup(new DefaultThreadFactory("http-worker"));
        this.bootstrap = new Bootstrap().group(group)
                .channel(NioSocketChannel.class);
        this.bootstrap
                .option(ChannelOption.SO_KEEPALIVE, true)
                .option(ChannelOption.TCP_NODELAY, true)
                .option(ChannelOption.SO_REUSEADDR, true)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutMillis.intValue());
        this.poolMap = new HttpChannelPoolMap(this.bootstrap, this.httpResponseFutureMap);
    }

    public void setMaxConnections(int maxConnections) {
        this.poolMap.setMaxConnections(maxConnections);
    }

    @Override
    public FullHttpResponse request(ServerAddress serverAddress, FullHttpRequest request) {
        HttpResponseFuture responseFuture = this.asyncRequest(serverAddress, request);
        try {
            return responseFuture.get(this.getReadTimeoutMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        } catch (TimeoutException e) {
            throw new ReadTimeoutException(String.format("读取超时，读取时长超过%d毫秒", this.getReadTimeoutMillis()), e);
        }
    }

    @Override
    public HttpResponseFuture asyncRequest(ServerAddress serverAddress, FullHttpRequest request) {
        this.beforeRequest(serverAddress, request);
        InetSocketAddress socketAddress = serverAddress.toSocketAddress();
        FixedChannelPool fixedChannelPool = this.poolMap.get(socketAddress);
        Future<Channel> future = fixedChannelPool.acquire();
        HttpResponseFuture responseFuture = new HttpResponseFuture();
        future.addListener(futureListener -> {
            if (futureListener.isSuccess()) {
                Channel channel = future.getNow();
                String channelId = channel.id().asLongText();
                this.httpResponseFutureMap.add(channelId, responseFuture);
                channel.writeAndFlush(request);
                fixedChannelPool.release(channel);
            }
        });
        return responseFuture;
    }

    protected void beforeRequest(ServerAddress serverAddress, FullHttpRequest request) {
        HttpHeaders headers = request.headers();
        headers.set(HttpHeaderNames.HOST, this.buildHost(serverAddress, request));
        headers.set(HttpHeaderNames.ACCEPT, "*/*");
        headers.add(HttpHeaderNames.ACCEPT_ENCODING, HttpHeaderValues.GZIP_DEFLATE);
        headers.add(HttpHeaderNames.ACCEPT_ENCODING, HttpHeaderValues.BR);
        headers.set(HttpHeaderNames.CONTENT_LENGTH, request.content().readableBytes());
    }

    protected String buildHost(ServerAddress serverAddress, FullHttpRequest request) {
        String host = serverAddress.getHost();
        int port = serverAddress.getPort();
        if (port != 80) {
            host += ":" + port;
        }
        return host;
    }

    public void setConnectTimeoutMillis(Long connectTimeoutMillis) {
        this.connectTimeoutMillis = connectTimeoutMillis;
        this.bootstrap.option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutMillis.intValue());
    }

    public void setReadTimeoutMillis(long readTimeoutMillis) {
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public long getConnectTimeoutMillis() {
        return connectTimeoutMillis;
    }

    public long getReadTimeoutMillis() {
        return readTimeoutMillis;
    }
}
