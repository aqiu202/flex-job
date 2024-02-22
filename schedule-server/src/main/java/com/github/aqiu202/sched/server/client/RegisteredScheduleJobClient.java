package com.github.aqiu202.sched.server.client;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.trans.client.ScheduleJobClient;
import com.github.aqiu202.sched.trans.server.ServerAddress;
import com.github.aqiu202.sched.core.task.TaskDescriptor;

import java.net.SocketAddress;
import java.util.List;

public class RegisteredScheduleJobClient implements ScheduleJobClient {

    private final ScheduleJobClient proxyClient;
    private final String address;
    // 客户端与服务端的网络延迟
    private long latency;

    public RegisteredScheduleJobClient(ScheduleJobClient proxyClient, SocketAddress address) {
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

    @Override
    public JobDescriptor addJob(Job<?> job) {
        return this.proxyClient.addJob(job);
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
