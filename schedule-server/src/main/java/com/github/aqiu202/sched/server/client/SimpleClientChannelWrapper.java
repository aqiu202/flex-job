package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;
import io.netty.channel.Channel;

public class SimpleClientChannelWrapper implements ClientChannelWrapper{
    private final Channel channel;
    private final RegisteredClientDescriptor client;

    public SimpleClientChannelWrapper(Channel channel, RegisteredClientDescriptor client) {
        this.channel = channel;
        this.client = client;
    }

    @Override
    public Channel getChannel() {
        return channel;
    }

    @Override
    public RegisteredClientDescriptor getClient() {
        return client;
    }
}
