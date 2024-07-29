package com.github.aqiu202.sched.server.handler;

import com.github.aqiu202.sched.server.ioc.InjectContext;

import javax.ws.rs.core.Application;
import java.util.Map;

public class NettyWebApplication extends Application {

    public NettyWebApplication(InjectContext context) {
        this.context = context;
        this.addPackage(this.getClass().getPackage().getName());
    }

    private final InjectContext context;

    public void addPackage(String pkg, boolean recursive) {
        if (this.context != null) {
            this.context.addPackage(pkg, recursive);
        }
    }

    public void addPackage(String pkg) {
        this.addPackage(pkg, true);
    }

    @Override
    public Map<String, Object> getProperties() {
        return super.getProperties();
    }

    public InjectContext getContext() {
        return context;
    }
}
