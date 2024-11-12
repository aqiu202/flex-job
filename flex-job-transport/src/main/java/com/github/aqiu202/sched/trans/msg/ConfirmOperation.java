package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;

public class ConfirmOperation implements MessageContent {

    private RegisteredClientDescriptor registeredClient;

    public ConfirmOperation() {
    }

    public ConfirmOperation(RegisteredClientDescriptor registeredClient) {
        this.registeredClient = registeredClient;
    }

    public RegisteredClientDescriptor getRegisteredClient() {
        return registeredClient;
    }

    public void setRegisteredClient(RegisteredClientDescriptor registeredClient) {
        this.registeredClient = registeredClient;
    }
}
