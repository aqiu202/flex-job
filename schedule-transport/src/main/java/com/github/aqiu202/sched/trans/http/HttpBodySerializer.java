package com.github.aqiu202.sched.trans.http;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public interface HttpBodySerializer {

    Charset DEFAULT_SERIALIZE_CHARSET = StandardCharsets.UTF_8;

    byte[] serialize(Object target);

    default Charset getDefaultCharset() {
        return DEFAULT_SERIALIZE_CHARSET;
    }

    default String serializeToString(Object target) {
        return new String(this.serialize(target), this.getDefaultCharset());
    }

    <T> T deserialize(byte[] source, Class<T> targetType);

    default <T> T deserialize(String source, Class<T> targetType) {
        return this.deserialize(source.getBytes(this.getDefaultCharset()), targetType);
    }
}
