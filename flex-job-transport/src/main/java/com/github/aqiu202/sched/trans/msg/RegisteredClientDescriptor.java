package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.trans.client.ClientDescriptor;

import java.net.SocketAddress;

public class RegisteredClientDescriptor extends ClientDescriptor {

    private String id;
    private String address;
    // 客户端与服务端的网络延迟
    private long latency;

    public RegisteredClientDescriptor(String id, ClientDescriptor proxy, SocketAddress address) {
        this.id = id;
        this.name = proxy.getName();
        this.weight = proxy.getWeight();
        this.available = proxy.isAvailable();
        this.jobs = proxy.getJobs();
        this.initializedTasks = proxy.getInitializedTasks();
        this.address = resolveClientAddress(address);
    }

    public RegisteredClientDescriptor() {
    }

    public String getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public JobDescriptor addJob(Job<?> job) {
        JobDescriptor descriptor = job.toDescriptor();
        this.getJobs().add(descriptor);
        return descriptor;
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
