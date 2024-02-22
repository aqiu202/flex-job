package com.github.aqiu202.sched.trans.serialize;

import io.protostuff.LinkedBuffer;
import io.protostuff.ProtostuffIOUtil;
import io.protostuff.Schema;
import io.protostuff.runtime.RuntimeSchema;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ProtostuffMessageSerializer implements MessageSerializer {

    private static final Map<Class<?>, Schema<?>> SCHEMA_CACHE = new ConcurrentHashMap<>();


    @Override
    public byte getSerializeMode() {
        return 2;
    }

    @Override
    public byte[] serialize(Object target) {
        if (target == null) {
            return null;
        }
        Class<?> targetType = target.getClass();
        LinkedBuffer buffer = LinkedBuffer.allocate();
        byte[] result;
        try {
            Schema schema = this.getSchema(targetType);
            result = ProtostuffIOUtil.toByteArray(target, schema, buffer);
        } finally {
            buffer.clear();
        }
        return result;
    }

    @Override
    public <T> T deserialize(byte[] source, Class<T> targetType) {
        //获取类的描述架构
        Schema schema = RuntimeSchema.getSchema(targetType);
        //创建结果类
        Object obj = schema.newMessage();
        //将结果类将内容补充完成。
        ProtostuffIOUtil.mergeFrom(source, obj, schema);
        return (T) obj;
    }

    private <T> Schema<T> getSchema(Class<T> targetType) {
        return (Schema<T>) SCHEMA_CACHE.compute(targetType, (k, v) -> {
            if (v == null) {
                v = RuntimeSchema.getSchema(k);
            }
            return v;
        });
    }
}
