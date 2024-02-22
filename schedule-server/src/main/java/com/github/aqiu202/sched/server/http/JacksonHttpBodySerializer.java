package com.github.aqiu202.sched.server.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.github.aqiu202.sched.core.http.HttpBodySerializer;
import com.github.aqiu202.sched.core.util.JacksonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class JacksonHttpBodySerializer implements HttpBodySerializer {

    private static final Logger log = LoggerFactory.getLogger(JacksonHttpBodySerializer.class);

    public static final JacksonHttpBodySerializer INSTANCE = new JacksonHttpBodySerializer();

    private static final ObjectMapper OBJECT_MAPPER = JacksonUtils.createObjectMapper();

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

    public <T> T deserialize(byte[] source, TypeReference<T> targetType) {
        try {
            return OBJECT_MAPPER.readValue(source, targetType);
        } catch (IOException e) {
            log.error("Json序列化异常", e);
            return null;
        }
    }


}
