package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;
import com.github.aqiu202.sched.trans.server.ServerAddress;

import java.net.SocketAddress;
import java.util.List;

public class RegisteredScheduleJobClient extends ClientDescriptor {

    private final ClientDescriptor proxyClient;
    private final String address;
    // 客户端与服务端的网络延迟
    private long latency;

    public RegisteredScheduleJobClient(ClientDescriptor proxyClient, SocketAddress address) {
        this.proxyClient = proxyClient;
        this.address = resolveClientAddress(address);
    }

    public String getAddress() {
        return address;
    }

    @Override
    public String getName() {
        return this.proxyClient.getName();
    }

    @Override
    public void setWeight(int weight) {
        this.proxyClient.setWeight(weight);
    }

    @Override
    public int getWeight() {
        return this.proxyClient.getWeight();
    }

    @Override
    public boolean isAvailable() {
        return this.proxyClient.isAvailable();
    }

    @Override
    public void setAvailable(boolean available) {
        this.proxyClient.setAvailable(available);
    }

    @Override
    public ServerAddress getWebEndpoint() {
        return this.proxyClient.getWebEndpoint();
    }

    public JobDescriptor addJob(Job<?> job) {
        JobDescriptor descriptor = job.toDescriptor();
        this.proxyClient.getJobs().add(descriptor);
        return descriptor;
    }

    public List<JobDescriptor> getJobs() {
        return this.proxyClient.getJobs();
    }

    @Override
    public List<TaskDescriptor> getInitializedTasks() {
        return this.proxyClient.getInitializedTasks();
    }

    public long getLatency() {
        return latency;
    }

    public void setLatency(long latency) {
        this.latency = latency;
    }

    private static String resolveClientAddress(SocketAddress address) {
        String addressText = String.valueOf(address);
        if (addressText.startsWith("/")) {
            addressText = addressText.substring(1);
        }
        return addressText;
    }
}
