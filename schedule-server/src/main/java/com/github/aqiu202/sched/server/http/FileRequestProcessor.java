package com.github.aqiu202.sched.server.http;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.http.*;

public interface FileRequestProcessor extends HttpRequestProcessor {

    String DEFAULT_TYPE = "html";

    ByteBuf processRequest(ReadableHttpRequest request);

    @Override
    default FullHttpResponse process(ReadableHttpRequest request) {
        ByteBuf responseBody = this.processRequest(request);
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK,
                responseBody);
        String path = request.getPath();
        int dotIndex = path.lastIndexOf(".");
        String suffix;
        if (dotIndex < 0) {
            suffix = DEFAULT_TYPE;
        } else {
            String rightContent = path.substring(dotIndex + 1).toLowerCase();
            if (rightContent.contains("/")) {
                suffix = DEFAULT_TYPE;
            } else {
                suffix = rightContent;
            }
        }
        String contentType = MIMETypes.getMIMEType(suffix);
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, contentType);
        return response;
    }
}
