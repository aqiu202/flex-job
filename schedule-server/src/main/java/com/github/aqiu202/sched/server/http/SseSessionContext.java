package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.core.util.CollectionUtils;
import com.github.aqiu202.sched.core.util.StringUtils;
import io.netty.channel.ChannelHandlerContext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SseSessionContext {

    private final Map<String, List<SseHandler>> sseHandlers = new ConcurrentHashMap<>();
    private final Map<ChannelHandlerContext, String> sessionMap = new ConcurrentHashMap<>();

    public void addSession(String tag, ChannelHandlerContext ctx) {
        sessionMap.put(ctx, tag);
        sseHandlers.compute(tag, (k, v) -> {
            if (v == null) {
                v = new ArrayList<>();
            }
            v.add(this.createSseHandler(ctx));
            return v;
        });
    }

    public void removeSession(ChannelHandlerContext ctx) {
        String tag = sessionMap.get(ctx);
        if (StringUtils.isNotBlank(tag)) {
            List<SseHandler> sseHandlers = this.sseHandlers.get(tag);
            if (CollectionUtils.isNotEmpty(sseHandlers)) {
                sseHandlers.removeIf(sseHandler -> sseHandler.matchChannelContext(ctx));
            }
        }
    }

    public void sendMessage(String tag, String message) {
        List<SseHandler> sseHandlers = this.sseHandlers.get(tag);
        if (CollectionUtils.isNotEmpty(sseHandlers)) {
            for (SseHandler sseHandler : sseHandlers) {
                sseHandler.sendMessage(message);
            }
        }
    }

    public void broadcastMessage(String message) {
        sseHandlers.values()
                .stream()
                .flatMap(Collection::stream)
                .forEach(sseHandler -> sseHandler.sendMessage(message));
    }

    protected SseHandler createSseHandler(ChannelHandlerContext ctx) {
        return new SimpleSseHandler(ctx);
    }
}
