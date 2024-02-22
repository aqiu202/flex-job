package com.github.aqiu202.sched.server.handler.controller;

import com.github.aqiu202.sched.server.http.ReadableHttpRequest;
import com.github.aqiu202.sched.server.http.SseSessionContext;
import com.github.aqiu202.sched.core.util.StringUtils;

import javax.inject.Inject;
import javax.inject.Named;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Named
@Path("/sse-apis")
public class SseController {

    @Inject
    private SseSessionContext sseSessionContext;

    @GET
    @Path("/console")
    @Consumes(MediaType.SERVER_SENT_EVENTS)
    public void console(ReadableHttpRequest request, @QueryParam("taskId") String taskId) {
        if (StringUtils.isBlank(taskId)) {
            throw new RuntimeException("taskId不能为空");
        }
        this.sseSessionContext.addSession(taskId, request.getChannelContext());
    }

    @GET
    @Path("/console/{taskId:\\d+}")
    @Consumes(MediaType.SERVER_SENT_EVENTS)
    public void consoleNew(ReadableHttpRequest request, @PathParam("taskId") String taskId) {
        if (StringUtils.isBlank(taskId)) {
            throw new RuntimeException("taskId不能为空");
        }
        this.sseSessionContext.addSession(taskId, request.getChannelContext());
    }
}
