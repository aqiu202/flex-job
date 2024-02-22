package com.github.aqiu202.sched.trans.server;

public class IPAddress implements ServerAddress {
    public IPAddress() {
    }

    public IPAddress(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public IPAddress(int port) {
        this.port = port;
    }

    private String host = ServerAddress.getLocalHost();
    private int port = 9099;

    public void setHost(String host) {
        this.host = host;
    }

    public void setPort(int port) {
        this.port = port;
    }

    @Override
    public String getHost() {
        return host;
    }

    @Override
    public int getPort() {
        return port;
    }

}
