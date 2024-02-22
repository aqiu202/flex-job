package com.github.aqiu202.sched.server.http;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;

import java.nio.charset.StandardCharsets;

public interface TextRequestProcessor extends HttpRequestProcessor {

    Object processRequest(ReadableHttpRequest request);

    @Override
    default FullHttpResponse process(ReadableHttpRequest request) {
        Object responseObject = this.processRequest(request);
        String responseText = responseObject == null ? "" : responseObject.toString();
        ByteBuf responseBody = Unpooled.copiedBuffer(responseText, StandardCharsets.UTF_8);
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK,
                responseBody);
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain;charset=UTF-8");
        return response;
    }
}
