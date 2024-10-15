package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.flex.core.msg.MessageHandlerContext;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.server.data.ClientNetworkRelation;
import com.github.aqiu202.sched.server.data.ClientSessionRelation;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;

import java.net.SocketAddress;
import java.util.List;
import java.util.stream.Collectors;

public class ClientManager {

    private final ClientNetworkRelation clientNetworkRelation = new ClientNetworkRelation();

    private final ClientSessionRelation clientSessionRelation = new ClientSessionRelation();

    private ClientStore clientStore = new SimpleClientStore();

    private ClientJobStore clientJobStore = new SimpleClientJobStore();

    public ClientStore getClientStore() {
        return clientStore;
    }

    public void setClientStore(ClientStore clientStore) {
        this.clientStore = clientStore;
    }

    public ClientJobStore getClientJobStore() {
        return clientJobStore;
    }

    public void setClientJobStore(ClientJobStore clientJobStore) {
        this.clientJobStore = clientJobStore;
    }

    public void registerClient(MessageHandlerContext ctx, ClientDescriptor client) {
        Channel channel = ctx.getCtx().channel();
        String clientName = client.getName();
        this.clientNetworkRelation.addClient(channel.remoteAddress(), clientName);
        this.clientSessionRelation.addSession(clientName, channel);
        RegisteredScheduleJobClient registeredClient = new RegisteredScheduleJobClient(client, channel.remoteAddress());
        this.getClientStore().addClient(registeredClient);
    }

    /**
     * 当客户端反馈Job可用后执行的逻辑
     * @param clientName 客户端名称
     */
    public void confirmClient(String clientName) {
        ClientDescriptor client = this.getClientStore().getClient(clientName);
        this.getClientJobStore().addClient(client);
        this.getClientStore().activeClient(clientName);
    }

    public boolean hasClient(ChannelHandlerContext ctx) {
        Channel channel = ctx.channel();
        SocketAddress socketAddress = channel.remoteAddress();
        return this.clientNetworkRelation.hasClient(socketAddress);
    }

    public void removeClient(ChannelHandlerContext ctx) {
        Channel channel = ctx.channel();
        SocketAddress socketAddress = channel.remoteAddress();
        String clientName = this.clientNetworkRelation.getClientName(socketAddress);
        this.clientNetworkRelation.removeClient(socketAddress);
        this.clientSessionRelation.remove(clientName);
        this.getClientStore().removeClient(clientName);
        this.getClientJobStore().removeClient(clientName);
    }

    public String getClientName(ChannelHandlerContext ctx) {
        return this.clientNetworkRelation.getClientName(ctx.channel().remoteAddress());
    }

    public List<ClientDescriptor> findClientsByJobId(String jobId) {
        return this.getClientJobStore().findClientNamesByJobId(jobId)
                .stream()
                .map(name -> this.getClientStore().getClient(name))
                .filter(ClientDescriptor::isAvailable)
                .collect(Collectors.toList());
    }

    public Channel getClientChannel(String clientName) {
        return this.clientSessionRelation.getSession(clientName);
    }

}
