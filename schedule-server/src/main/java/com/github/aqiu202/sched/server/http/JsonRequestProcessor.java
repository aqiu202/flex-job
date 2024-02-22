package com.github.aqiu202.sched.server.http;

import com.github.aqiu202.sched.core.util.JacksonUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;
import io.netty.util.CharsetUtil;

public interface JsonRequestProcessor extends HttpRequestProcessor {

    Object processRequest(ReadableHttpRequest request);

    @Override
    default FullHttpResponse process(ReadableHttpRequest request) {
        Object responseObject = this.processRequest(request);
        ByteBuf responseBody;
        if (responseObject == null) {
            responseBody = Unpooled.copiedBuffer("{}", CharsetUtil.UTF_8);
        } else if (responseObject instanceof ByteBuf) {
            responseBody = ((ByteBuf) responseObject);
        } else {
            byte[] bytes = JacksonUtils.toBytes(responseObject);
            responseBody = Unpooled.copiedBuffer(bytes);
        }
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK,
                responseBody);
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "application/json;charset=UTF-8");
        return response;
    }
}
