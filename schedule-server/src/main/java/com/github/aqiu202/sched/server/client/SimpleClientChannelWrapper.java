package com.github.aqiu202.sched.server.client;


import com.github.aqiu202.sched.trans.client.ScheduleJobClient;
import io.netty.channel.Channel;

public class SimpleClientChannelWrapper implements ClientChannelWrapper{
    private final Channel channel;
    private final ScheduleJobClient client;

    public SimpleClientChannelWrapper(Channel channel, ScheduleJobClient client) {
        this.channel = channel;
        this.client = client;
    }

    @Override
    public Channel getChannel() {
        return channel;
    }

    @Override
    public ScheduleJobClient getClient() {
        return client;
    }
}
