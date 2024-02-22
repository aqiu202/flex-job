package com.github.aqiu202.sched.server.handler.controller;

import com.github.aqiu202.sched.trans.client.ScheduleJobClient;
import com.github.aqiu202.sched.server.client.ClientStore;
import com.github.aqiu202.sched.server.data.JsonResult;
import com.github.aqiu202.sched.trans.msg.simple.RegisterOperation;

import javax.inject.Inject;
import javax.inject.Named;
import javax.ws.rs.BeanParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;

@Named
@Path("apis")
public class ClientController {

    @Inject
    private ClientStore clientStore;

    @GET
    @Path("/clients")
    public JsonResult clients() {
        return JsonResult.ok(this.clientStore.getAll());
    }

    @POST
    @Path("/clients")
    public JsonResult modifyClient(@BeanParam RegisterOperation param) {
        String name = param.getName();
        ScheduleJobClient client = this.clientStore.getClient(name);
        if (client == null) {
            throw new RuntimeException(String.format("客户端不存在[%s]", name));
        }
        client.setWeight(param.getWeight());
        return JsonResult.ok();
    }

    @GET
    @Path("client/jobs")
    public JsonResult clientJobs(String name) {
        ScheduleJobClient client = this.clientStore.getClient(name);
        if (client != null) {
            return JsonResult.judge(client.getJobs());
        }
        throw new RuntimeException(String.format("客户端[%s]不存在", name));
    }

}
