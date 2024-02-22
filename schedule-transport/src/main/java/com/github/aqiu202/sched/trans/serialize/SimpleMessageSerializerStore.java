package com.github.aqiu202.sched.trans.serialize;

import java.util.HashMap;
import java.util.Map;

public class SimpleMessageSerializerStore implements MessageSerializerStore {

    private final Map<Integer, MessageSerializer> serializerMap = new HashMap<>();

    public static final SimpleMessageSerializerStore INSTANCE = new SimpleMessageSerializerStore();

    public SimpleMessageSerializerStore() {
        this.register(JsonMessageSerializer.INSTANCE);
        this.register(new ProtostuffMessageSerializer());
    }

    @Override
    public void register(MessageSerializer messageSerializer) {
        byte serializeMode = messageSerializer.getSerializeMode();
        this.serializerMap.put((int) serializeMode, messageSerializer);
    }

    @Override
    public void unregister(int serializeMode) {
        this.serializerMap.remove(serializeMode);
    }

    @Override
    public MessageSerializer findMessageSerializer(int serializeMode) {
        return this.serializerMap.get(serializeMode);
    }

}
