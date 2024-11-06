package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.flex.core.msg.MessageHandlerContext;
import com.github.aqiu202.flex.util.StringUtils;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.server.data.ClientNetworkRelation;
import com.github.aqiu202.sched.server.data.ClientSessionRelation;
import com.github.aqiu202.sched.trans.msg.RegisterOperationResult;
import com.github.aqiu202.sched.trans.msg.RegisteredClientDescriptor;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;

import java.net.SocketAddress;
import java.util.List;
import java.util.stream.Collectors;

public class ClientManager {

    private final ClientNetworkRelation clientNetworkRelation = new ClientNetworkRelation();

    private final ClientSessionRelation clientSessionRelation = new ClientSessionRelation();

    private ClientStore clientStore = new RAMClientStore();

    private ClientJobStore clientJobStore = new RAMClientJobStore();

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

    public RegisteredClientDescriptor registerClient(MessageHandlerContext ctx, ClientDescriptor client) {
        Channel channel = ctx.getCtx().channel();
        SocketAddress remoteAddress = channel.remoteAddress();
        RegisteredClientDescriptor registeredClient = this.getClientStore().addClient(client, remoteAddress);
        String clientId = registeredClient.getId();
        this.clientNetworkRelation.addClient(remoteAddress, clientId);
        this.clientSessionRelation.addSession(clientId, channel);
        return registeredClient;
    }

    /**
     * 当客户端反馈Job可用后执行的逻辑
     * @param clientId 客户端ID
     */
    public void confirmClient(String clientId) {
        RegisteredClientDescriptor client = this.getClientStore().findById(clientId);
        this.getClientJobStore().addClient(client);
        this.getClientStore().activeClient(clientId);
    }

    public boolean hasClient(ChannelHandlerContext ctx) {
        Channel channel = ctx.channel();
        SocketAddress socketAddress = channel.remoteAddress();
        return this.clientNetworkRelation.hasClient(socketAddress);
    }

    public void removeClient(ChannelHandlerContext ctx) {
        Channel channel = ctx.channel();
        SocketAddress socketAddress = channel.remoteAddress();
        String clientId = this.clientNetworkRelation.getClientId(socketAddress);
        this.clientNetworkRelation.removeClient(socketAddress);
        this.clientSessionRelation.remove(clientId);
        this.getClientStore().removeClient(clientId);
        this.getClientJobStore().removeClient(clientId);
    }

    public String getClientId(ChannelHandlerContext ctx) {
        return this.clientNetworkRelation.getClientId(ctx.channel().remoteAddress());
    }

    public RegisteredClientDescriptor getRegisteredClient(ChannelHandlerContext ctx) {
        String clientId = this.getClientId(ctx);
        if (StringUtils.isNotBlank(clientId)) {
            return this.getClientStore().findById(clientId);
        }
        return null;
    }

    public List<RegisteredClientDescriptor> findClientsByJobId(String jobId) {
        return this.getClientJobStore().findClientIdsByJobId(jobId)
                .stream()
                .map(id -> this.getClientStore().findById(id))
                .filter(ClientDescriptor::isAvailable)
                .collect(Collectors.toList());
    }

    public Channel getClientChannel(String clientId) {
        return this.clientSessionRelation.getSession(clientId);
    }

}
