package com.github.aqiu202.sched.trans.serialize;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.aqiu202.sched.core.util.JacksonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class JsonMessageSerializer implements MessageSerializer {

    private static final Logger log = LoggerFactory.getLogger(JsonMessageSerializer.class);

    public static final JsonMessageSerializer INSTANCE = new JsonMessageSerializer();

    private static final ObjectMapper OBJECT_MAPPER = JacksonUtils.createObjectMapper();

    @Override
    public byte getSerializeMode() {
        return 1;
    }

    @Override
    public byte[] serialize(Object target) {
        try {
            return OBJECT_MAPPER.writeValueAsBytes(target);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    @Override
    public <T> T deserialize(byte[] source, Class<T> targetType) {
        try {
            return OBJECT_MAPPER.readValue(source, targetType);
        } catch (IOException e) {
            log.error("Json序列化异常", e);
            return null;
        }
    }

}
