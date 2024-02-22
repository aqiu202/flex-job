package com.github.aqiu202.sched.trans.codec;

import com.github.aqiu202.sched.trans.serialize.MessageSerializerStore;
import com.github.aqiu202.sched.trans.serialize.SimpleMessageSerializerStore;
import io.netty.handler.codec.MessageToMessageEncoder;

public abstract class MessageSerializeEncoder<T, S extends MessageSerializeEncoder<?, ?>> extends MessageToMessageEncoder<T> {

    private MessageSerializerStore messageSerializerStore = SimpleMessageSerializerStore.INSTANCE;

    public S setMessageSerializerStore(MessageSerializerStore messageSerializerStore) {
        this.messageSerializerStore = messageSerializerStore;
        return (S) this;
    }

    public MessageSerializerStore getMessageSerializerStore() {
        return messageSerializerStore;
    }
}
