package com.github.aqiu202.sched.trans.msg;

import com.github.aqiu202.flex.core.msg.MessageContent;

public class RegisterOperationResult implements MessageContent {

    private RegisteredClientDescriptor registeredClient;

    public RegisterOperationResult() {
    }

    public RegisterOperationResult(RegisteredClientDescriptor registeredClient) {
        this.registeredClient = registeredClient;
    }

    public RegisteredClientDescriptor getRegisteredClient() {
        return registeredClient;
    }

    public void setRegisteredClient(RegisteredClientDescriptor registeredClient) {
        this.registeredClient = registeredClient;
    }
}
