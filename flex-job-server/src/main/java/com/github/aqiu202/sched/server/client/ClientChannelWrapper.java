package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;
import io.netty.channel.Channel;

public interface ClientChannelWrapper {

    Channel getChannel();

    RegisteredClientDescriptor getClient();
}
