package com.github.aqiu202.sched.server.data;

import io.netty.channel.Channel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientSessionRelation {

    private final Map<String, Channel> channelMap = new ConcurrentHashMap<>();

    public void addSession(String clientName, Channel channel) {
        this.channelMap.put(clientName, channel);
    }

    public void addSessionIfAbsent(String clientName, Channel channel) {
        this.channelMap.putIfAbsent(clientName, channel);
    }

    public Channel getSession(String clientName) {
        return this.channelMap.get(clientName);
    }

    public void remove(String clientName) {
        this.channelMap.remove(clientName);
    }
}
