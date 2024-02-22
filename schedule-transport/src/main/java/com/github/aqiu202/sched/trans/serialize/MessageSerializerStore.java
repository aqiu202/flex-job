package com.github.aqiu202.sched.trans.serialize;

public interface MessageSerializerStore {

    void register(MessageSerializer messageSerializer);

    void unregister(int serializeMode);

    MessageSerializer findMessageSerializer(int serializeMode);

    default byte[] serialize(int serializeMode, Object target) {
        MessageSerializer messageSerializer = this.findMessageSerializer(serializeMode);
        if (messageSerializer != null) {
            return messageSerializer.serialize(target);
        }
        return null;
    }

    default <T> T deserialize(int serializeMode, byte[] source, Class<T> targetType) {
        MessageSerializer messageSerializer = this.findMessageSerializer(serializeMode);
        if (messageSerializer != null && targetType != null) {
            return messageSerializer.deserialize(source, targetType);
        }
        return null;
    }

}
