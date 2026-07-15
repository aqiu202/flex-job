package com.github.aqiu202.sched.server.controller;

import com.github.aqiu202.flex.server.http.req.ReadableHttpRequest;
import com.github.aqiu202.flex.server.http.sse.SseSessionContext;
import com.github.aqiu202.flex.util.StringUtils;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Singleton
@Path("/sse-apis")
public class SseController {

    @Inject
    private SseSessionContext sseSessionContext;

    @GET
    @Path("/console")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    public void console(ReadableHttpRequest request, @QueryParam("taskId") String taskId) {
        if (StringUtils.isBlank(taskId)) {
            throw new RuntimeException("taskId不能为空");
        }
        this.sseSessionContext.addSession(taskId, request.getChannelContext());
    }

    @GET
    @Path("/console/{taskId:\\d+}")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    public void consoleNew(ReadableHttpRequest request, @PathParam("taskId") String taskId) {
        if (StringUtils.isBlank(taskId)) {
            throw new RuntimeException("taskId不能为空");
        }
        this.sseSessionContext.addSession(taskId, request.getChannelContext());
    }
}
