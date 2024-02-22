package com.github.aqiu202.sched.server.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.aqiu202.sched.core.util.ClassUtils;
import com.github.aqiu202.sched.core.util.CollectionUtils;
import com.github.aqiu202.sched.core.util.JacksonUtils;
import com.github.aqiu202.sched.core.util.StringUtils;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.cookie.Cookie;
import io.netty.handler.codec.http.cookie.ServerCookieDecoder;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class SimpleReadableHttpRequest implements ReadableHttpRequest {

    private final FullHttpRequest originRequest;
    private final QueryStringDecoder urlDecoder;
    private final ChannelHandlerContext channelContext;
    private final URI uri;
    private final String contextPath;
    private String path;
    private String relativePath;
    private String rawPath;
    private String content;
    private List<Cookie> cookies;
    private static final JacksonHttpBodySerializer JACKSON_SERIALIZER = JacksonHttpBodySerializer.INSTANCE;

    public SimpleReadableHttpRequest(ChannelHandlerContext channelContext, String contextPath, FullHttpRequest request) {
        this.channelContext = channelContext;
        this.contextPath = contextPath;
        this.originRequest = request;
        String uri = this.originRequest.uri();
        this.uri = URI.create(uri);
        this.urlDecoder = new QueryStringDecoder(uri);
    }

    private Map<String, List<String>> queryParameters;
    private Map<String, List<String>> formParameters;
    private Map<String, List<String>> parameters;
    private Map<String, String> simpleParameters;

    @Override
    public Map<String, List<String>> getParameters() {
        if (this.parameters == null) {
            Map<String, List<String>> queryParameters = this.getQueryParameters();
            this.parameters = this.copyMap(queryParameters);
            // 如果body是url编码方式传参则合并到query的参数里
            if (this.isUrlEncodeContent()) {
                Map<String, List<String>> formParameters = this.getFormParameters();
                for (Map.Entry<String, List<String>> entry : this.copyMap(formParameters).entrySet()) {
                    String key = entry.getKey();
                    List<String> value = entry.getValue();
                    this.parameters.compute(key, (k, v) -> {
                        if (v == null) {
                            v = new ArrayList<>();
                        }
                        v.addAll(value);
                        return v;
                    });
                }
            }
        }

        return this.parameters;
    }

    @Override
    public Map<String, List<String>> getQueryParameters() {
        if (this.queryParameters == null) {
            this.queryParameters = this.urlDecoder.parameters();
        }
        return queryParameters;
    }

    @Override
    public Map<String, List<String>> getFormParameters() {
        if (this.formParameters == null) {
            if (this.isUrlEncodeContent()) {
                String contentString = this.getContent();
                QueryStringDecoder contentDecoder = new QueryStringDecoder(contentString);
                this.formParameters = contentDecoder.parameters();
            } else {
                this.formParameters = new HashMap<>();
            }
        }
        return formParameters;
    }

    @Override
    public Map<String, String> getSimpleParameters() {
        if (this.simpleParameters == null) {
            this.simpleParameters = this.convertToSingleMap(this.getParameters());
        }
        return this.simpleParameters;
    }

    @Override
    public List<String> getParameter(String name) {
        return this.getParameters().get(name);
    }

    @Override
    public List<String> getQueryParameter(String name) {
        return this.getQueryParameters().get(name);
    }

    @Override
    public List<String> getFormParameter(String name) {
        return this.getFormParameters().get(name);
    }

    @Override
    public String getFirstQueryParameter(String name) {
        String result = null;
        List<String> values = this.getQueryParameter(name);
        if (CollectionUtils.isNotEmpty(values)) {
            result = values.get(0);
        }
        return result;
    }

    @Override
    public String getFirstFormParameter(String name) {
        String result = null;
        List<String> values = this.getFormParameter(name);
        if (CollectionUtils.isNotEmpty(values)) {
            result = values.get(0);
        }
        return result;
    }

    @Override
    public String getFirstParameter(String name) {
        String result = null;
        List<String> values = this.getParameter(name);
        if (CollectionUtils.isNotEmpty(values)) {
            result = values.get(0);
        }
        return result;
    }

    @Override
    public List<Cookie> getCookies() {
        if (this.cookies == null) {
            this.cookies = Collections.unmodifiableList(this.getHeaders().getAll(HttpHeaderNames.COOKIE).stream()
                    .map(ServerCookieDecoder.STRICT::decode)
                    .flatMap(Collection::stream)
                    .collect(Collectors.toList()));
        }
        return cookies;
    }

    @Override
    public ChannelHandlerContext getChannelContext() {
        return channelContext;
    }

    @Override
    public FullHttpRequest getOriginRequest() {
        return this.originRequest;
    }

    @Override
    public String getContextPath() {
        return contextPath;
    }

    @Override
    public String getPath() {
        if (this.path == null) {
            this.path = this.uri.getPath();
        }
        return this.path;
    }

    @Override
    public String getRelativePath() {
        if (this.relativePath == null) {
            this.relativePath = ReadableHttpRequest.super.getRelativePath();
        }
        return relativePath;
    }

    @Override
    public String getRawPath() {
        if (this.rawPath == null) {
            this.rawPath = this.uri.getRawPath();
        }
        return this.rawPath;
    }

    @Override
    public String getRawQuery() {
        return this.urlDecoder.rawQuery();
    }

    @Override
    public String getContent(Charset charset) {
        if (this.content == null) {
            this.content = this.originRequest.content().toString(charset);
        }
        return this.content;
    }

    @Override
    public <T> T readContentAs(Class<T> targetType) {
        String content = this.getContent();
        if (StringUtils.isBlank(content)) {
            return null;
        }
        return JACKSON_SERIALIZER.deserialize(content.getBytes(StandardCharsets.UTF_8),
                targetType);
    }

    @Override
    public <T> T readContentAs(TypeReference<T> targetType) {
        String content = this.getContent();
        if (StringUtils.isBlank(content)) {
            return null;
        }
        return JACKSON_SERIALIZER.deserialize(content.getBytes(StandardCharsets.UTF_8),
                targetType);
    }

    @Override
    public <T> T readParametersAs(Class<T> targetType) {
        return JacksonUtils.convert(this.getSimpleParameters(), targetType);
    }

    @Override
    public <T> T readParametersAs(TypeReference<T> targetType) {
        Type type = targetType.getType();
        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Type rawType = parameterizedType.getRawType();
            // 如果参数原始类型是Map类型
            if (rawType instanceof Class && ClassUtils.isMap((Class<?>) rawType)) {
                // 获取Map的value类型
                Type actualType = ClassUtils.getActualType(((ParameterizedType) type), 1);
                // 如果value类型也包含泛型
                if (actualType instanceof ParameterizedType) {
                    Type rawValueType = ((ParameterizedType) actualType).getRawType();
                    // 如果value类型是Collection类型
                    if (rawValueType instanceof Class && ClassUtils.isCollection((Class<?>) rawValueType)) {
                        return JacksonUtils.convert(this.getParameters(), targetType);
                    }
                }
            }
        }
        return JacksonUtils.convert(this.getSimpleParameters(), targetType);
    }

    public <T> Map<String, T> convertToSingleMap(Map<String, List<T>> listMap) {
        Map<String, T> result = new HashMap<>();
        for (Map.Entry<String, List<T>> entry : listMap.entrySet()) {
            String key = entry.getKey();
            List<T> value = entry.getValue();
            if (!value.isEmpty()) {
                result.put(key, value.get(0));
            }
        }
        return result;
    }

    private Map<String, List<String>> copyMap(Map<String, List<String>> map) {
        Map<String, List<String>> result = new HashMap<>();
        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            String key = entry.getKey();
            List<String> value = entry.getValue();
            result.put(key, new ArrayList<>(value));
        }
        return result;
    }

}
