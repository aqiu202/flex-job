package com.github.aqiu202.sched.trans.http;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.pool.AbstractChannelPoolMap;
import io.netty.channel.pool.FixedChannelPool;

import java.net.InetSocketAddress;

public class HttpChannelPoolMap extends AbstractChannelPoolMap<InetSocketAddress, FixedChannelPool> {

    private final Bootstrap bootstrap;
    private int maxConnections = 10;

    private final HttpResponseFutureMap responseFutureMap;

    public HttpChannelPoolMap(Bootstrap bootstrap, HttpResponseFutureMap responseFutureMap) {
        this.bootstrap = bootstrap;
        this.responseFutureMap = responseFutureMap;
    }

    public int getMaxConnections() {
        return maxConnections;
    }

    public void setMaxConnections(int maxConnections) {
        this.maxConnections = maxConnections;
    }

    @Override
    protected FixedChannelPool newPool(InetSocketAddress key) {
        return new FixedChannelPool(this.bootstrap.remoteAddress(key),
                new NettyChannelPoolHandler(this.responseFutureMap), this.maxConnections);
    }
}
