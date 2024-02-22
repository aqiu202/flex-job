package com.github.aqiu202.sched.trans.codec;

import com.github.aqiu202.sched.trans.serialize.MessageSerializerStore;
import com.github.aqiu202.sched.trans.serialize.SimpleMessageSerializerStore;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.MessageToMessageDecoder;

public abstract class MessageSerializeDecoder<T extends MessageSerializeDecoder<?>> extends MessageToMessageDecoder<ByteBuf> {

    private MessageSerializerStore messageSerializerStore = SimpleMessageSerializerStore.INSTANCE;

    public T setMessageSerializerStore(MessageSerializerStore messageSerializerStore) {
        this.messageSerializerStore = messageSerializerStore;
        return (T) this;
    }

    public MessageSerializerStore getMessageSerializerStore() {
        return messageSerializerStore;
    }
}
