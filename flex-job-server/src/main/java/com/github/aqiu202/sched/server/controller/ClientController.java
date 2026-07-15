package com.github.aqiu202.sched.server.controller;

import com.github.aqiu202.sched.server.param.ClientModifyParam;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.server.client.ClientStore;
import com.github.aqiu202.sched.server.data.JsonResult;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

@Singleton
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
    public JsonResult modifyClient(@BeanParam ClientModifyParam param) {
        String id = param.getId();
        ClientDescriptor client = this.clientStore.findById(id);
        if (client == null) {
            throw new RuntimeException(String.format("客户端不存在[%s]", id));
        }
        client.setWeight(param.getWeight());
        return JsonResult.ok();
    }

    @GET
    @Path("client/jobs")
    public JsonResult clientJobs(String id) {
        ClientDescriptor client = this.clientStore.findById(id);
        if (client != null) {
            return JsonResult.judge(client.getJobs());
        }
        throw new RuntimeException(String.format("客户端[%s]不存在", id));
    }

}
