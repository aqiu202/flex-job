package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.trans.client.ScheduleJobClient;
import io.netty.channel.Channel;

public interface ClientChannelWrapper {

    Channel getChannel();

    ScheduleJobClient getClient();
}
