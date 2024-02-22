package com.github.aqiu202.sched.server.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.aqiu202.sched.core.util.StringUtils;
import com.github.aqiu202.sched.server.manage.ServerWorker;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.cookie.Cookie;

import javax.ws.rs.core.MediaType;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public interface ReadableHttpRequest {

    ChannelHandlerContext getChannelContext();

    Map<String, List<String>> getQueryParameters();

    Map<String, List<String>> getFormParameters();

    Map<String, List<String>> getParameters();

    Map<String, String> getSimpleParameters();

    List<String> getParameter(String name);

    List<String> getQueryParameter(String name);

    String getFirstQueryParameter(String name);

    List<String> getFormParameter(String name);

    String getFirstFormParameter(String name);

    String getFirstParameter(String name);

    List<Cookie> getCookies();

    default Cookie getCookie(String name) {
        List<Cookie> cookies = this.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (StringUtils.equals(cookie.name(), name)) {
                    return cookie;
                }
            }
        }
        return null;
    }

    default String getCookieValue(String name) {
        Cookie cookie = this.getCookie(name);
        if (cookie != null) {
            return cookie.value();
        }
        return null;
    }

    default String getFirstParameter(String name, Supplier<String> other) {
        String value = this.getFirstParameter(name);
        if (StringUtils.isBlank(value) && other != null) {
            return other.get();
        }
        return value;
    }

    default HttpHeaders getHeaders() {
        return this.getOriginRequest().headers();
    }

    FullHttpRequest getOriginRequest();

    default HttpMethod getMethod() {
        return this.getOriginRequest().method();
    }

    default String getUrl() {
        return this.getOriginRequest().uri();
    }

    String getContextPath();

    String getPath();

    default String getRelativePath() {
        String contextPath = this.getContextPath();
        String path = this.getPath();
        if (StringUtils.equals(contextPath, ServerWorker.ROOT_PATH)) {
            return path;
        }
        return path.replaceFirst(this.getContextPath(), "");
    }

    String getRawPath();

    String getRawQuery();

    default String getContentType() {
        return this.getHeaders().get(HttpHeaderNames.CONTENT_TYPE);
    }

    default MediaType getMediaType() {
        return MediaTypeUtils.resolveMediaType(this.getContentType());
    }

    default boolean isJsonContent() {
        return HttpHeaderValues.APPLICATION_JSON.contentEqualsIgnoreCase(this.getContentType());
    }

    default boolean isUrlEncodeContent() {
        return HttpHeaderValues.APPLICATION_X_WWW_FORM_URLENCODED.contentEqualsIgnoreCase(this.getContentType());
    }

    default String getContent() {
        return this.getContent(StandardCharsets.UTF_8);
    }

    String getContent(Charset charset);

    <T> T readContentAs(Class<T> targetType);

    <T> T readContentAs(TypeReference<T> targetType);

    <T> T readParametersAs(Class<T> targetType);

    <T> T readParametersAs(TypeReference<T> targetType);

}
