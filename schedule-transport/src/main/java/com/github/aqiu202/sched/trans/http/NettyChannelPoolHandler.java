package com.github.aqiu202.sched.trans.http;

import io.netty.channel.Channel;
import io.netty.channel.pool.ChannelPoolHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpContentDecompressor;
import io.netty.handler.codec.http.HttpObjectAggregator;

/**
 * @author xuqiu 2023/05/08
 */
public class NettyChannelPoolHandler implements ChannelPoolHandler {

    private final HttpResponseFutureMap responseFutureMap;

    public NettyChannelPoolHandler(HttpResponseFutureMap responseFutureMap) {
        this.responseFutureMap = responseFutureMap;
    }

    @Override
    public void channelReleased(Channel ch) throws Exception {
    }

    @Override
    public void channelAcquired(Channel ch) throws Exception {
    }

    @Override
    public void channelCreated(Channel ch) throws Exception {
        SocketChannel channel = (SocketChannel) ch;
        channel.config().setKeepAlive(true);
        channel.config().setTcpNoDelay(true);
        channel.pipeline()
                .addLast(new HttpClientCodec())
                .addLast(new HttpObjectAggregator(65536))
                .addLast(new HttpContentDecompressor())
                .addLast(new HttpResponseDispatcherHandler(this.responseFutureMap));

    }
}
