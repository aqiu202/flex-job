package com.github.aqiu202.sched.server.data;

import io.netty.channel.Channel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientSessionRelation {

    private final Map<String, Channel> channelMap = new ConcurrentHashMap<>();

    public void addSession(String clientId, Channel channel) {
        this.channelMap.put(clientId, channel);
    }

    public void addSessionIfAbsent(String clientId, Channel channel) {
        this.channelMap.putIfAbsent(clientId, channel);
    }

    public Channel getSession(String clientId) {
        return this.channelMap.get(clientId);
    }

    public void remove(String clientId) {
        this.channelMap.remove(clientId);
    }
}
