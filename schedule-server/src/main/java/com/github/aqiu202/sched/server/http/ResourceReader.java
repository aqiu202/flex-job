package com.github.aqiu202.sched.server.http;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.io.IOException;
import java.io.InputStream;

public class ResourceReader {
    private ClassLoader classLoader;

    public ByteBuf readResource(String path) {
        if (this.classLoader == null) {
            this.classLoader = Thread.currentThread().getContextClassLoader();
        }
        try (InputStream is = this.readResourceAsStream(path)) {
            if (is == null) {
                throw new RuntimeException("资源不存在：" + path);
            }
            ByteBuf buffer = Unpooled.buffer();
            int bufSize = 1024;
            byte[] bufArr = new byte[bufSize];
            int index;
            while ((index = is.read(bufArr)) != -1) {
                buffer.writeBytes(bufArr, 0, index);
            }
            return buffer;
        } catch (IOException e) {
            throw new RuntimeException("资源读取异常");
        }
    }

    public InputStream readResourceAsStream(String path) {
        if (this.classLoader == null) {
            this.classLoader = Thread.currentThread().getContextClassLoader();
        }
        return this.classLoader.getResourceAsStream(path);
    }
}
