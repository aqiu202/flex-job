package com.github.aqiu202.sched.server.http.method;


import com.fasterxml.jackson.core.type.TypeReference;
import com.github.aqiu202.sched.util.*;
import com.github.aqiu202.sched.server.http.ReadableHttpRequest;
import com.github.aqiu202.sched.server.http.path.HttpPath;
import com.github.aqiu202.sched.server.http.path.PathVariableResolver;
import com.github.aqiu202.sched.server.http.path.PathVariables;
import com.github.aqiu202.sched.server.http.path.SimplePathVariableResolver;
import io.netty.handler.codec.http.HttpHeaders;
import io.netty.handler.codec.http.cookie.Cookie;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class SimpleMethodParameterResolver implements MethodParameterResolver {

    private static final Logger log = LoggerFactory.getLogger(SimpleMethodParameterResolver.class);

    private final PathVariableResolver pathVariableResolver = new SimplePathVariableResolver();
    private final ParameterNamesResolver parameterNamesResolver = new ProxyParameterNamesResolver();

    @Override
    public Object[] resolveParameters(HttpPath httpPath, ReadableHttpRequest request, Method method) {
        // TODO jax-rs 注解注入逻辑解析
        String[] parameterNames = parameterNamesResolver.resolveParameterNames(method);
        int parameterCount = method.getParameterCount();
        Object[] args = new Object[parameterCount];
        Parameter[] parameters = method.getParameters();
        for (int i = 0; i < parameterCount; i++) {
            Parameter parameter = parameters[i];
            Class<?> type = parameter.getType();
            String name = parameterNames[i];
            QueryParam queryParam;
            FormParam formParam;
            HeaderParam headerParam;
            CookieParam cookieParam;
            PathParam pathParam;
            if (ReadableHttpRequest.class.isAssignableFrom(parameter.getType())) {
                args[i] = request;
            } else if (HttpHeaders.class.isAssignableFrom(type)) {
                args[i] = request.getHeaders();
            } else if ((pathParam = ReflectionUtils.findAnnotation(parameter, PathParam.class)) != null) {
                PathVariables pathVariables = this.pathVariableResolver.resolve(httpPath, request.getRelativePath());
                if (pathVariables == null) {
                    log.error("路径匹配异常:{}<==>{}", httpPath.getPath(), request.getRelativePath());
                    throw new RuntimeException(String.format("路径匹配异常:%s<==>%s", httpPath.getPath(), request.getRelativePath()));
                } else if (ClassUtils.isBasicType(type)) {
                    String value = pathParam.value();
                    if (StringUtils.isNotBlank(value)) {
                        name = value;
                        args[i] = this.convertWithDefaultValue(pathVariables.getPathVariableValue(name), type, parameter);
                    }
                } else {
                    log.error("不支持的类型注入:{}", type);
                }
            } else if ((queryParam = ReflectionUtils.findAnnotation(parameter, QueryParam.class)) != null) {
                String value = queryParam.value();
                if (StringUtils.isNotBlank(value)) {
                    name = value;
                }
                if (ClassUtils.isBasicType(type)) {
                    args[i] = this.convertWithDefaultValue(request.getFirstQueryParameter(name), type, parameter);
                } else if (ClassUtils.isCollection(type)) {
                    args[i] = this.convertWithDefaultValue(request.getQueryParameter(name), parameter.getParameterizedType(), parameter);
                }
            } else if ((formParam = ReflectionUtils.findAnnotation(parameter, FormParam.class)) != null) {
                String value = formParam.value();
                if (StringUtils.isNotBlank(value)) {
                    name = value;
                }
                if (ClassUtils.isBasicType(type)) {
                    args[i] = this.convertWithDefaultValue(request.getFirstFormParameter(name), type, parameter);
                } else if (ClassUtils.isCollection(type)) {
                    args[i] = this.convertWithDefaultValue(request.getFormParameter(name), parameter.getParameterizedType(), parameter);
                }
            } else if ((headerParam = ReflectionUtils.findAnnotation(parameter, HeaderParam.class)) != null) {
                HttpHeaders headers = request.getHeaders();
                String value = headerParam.value();
                if (StringUtils.isNotBlank(value)) {
                    name = value;
                }
                if (ClassUtils.isBasicType(type)) {
                    args[i] = this.convertWithDefaultValue(headers.get(name), type, parameter);
                } else if (ClassUtils.isCollection(type)) {
                    args[i] = this.convertWithDefaultValue(headers.getAll(name), parameter.getParameterizedType(), parameter);
                }
            } else if ((cookieParam = ReflectionUtils.findAnnotation(parameter, CookieParam.class)) != null) {
                String value = cookieParam.value();
                if (StringUtils.isNotBlank(value)) {
                    Cookie cookie = request.getCookie(value);
                    if (cookie != null) {
                        if (ClassUtils.isBasicType(type)) {
                            args[i] = this.convertWithDefaultValue(cookie.value(), type, parameter);
                        } else if (Cookie.class.isAssignableFrom(type)) {
                            args[i] = cookie;
                        }
                    }
                }
            } else if (ReflectionUtils.isAnnotationPresent(parameter, BeanParam.class)) {
                MediaType mediaType = request.getMediaType();
                if (MediaType.APPLICATION_JSON_TYPE.isCompatible(mediaType)) {
                    args[i] = request.readContentAs(new TypeReference<Object>() {
                        @Override
                        public Type getType() {
                            return parameter.getParameterizedType();
                        }
                    });
                }
            } else if (ClassUtils.isBasicType(type)) {
                args[i] = this.convertWithDefaultValue(request.getFirstParameter(name), type, parameter);
            } else if (ClassUtils.isMap(type)) {
                args[i] = request.readParametersAs(new TypeReference<Object>() {
                    @Override
                    public Type getType() {
                        return parameter.getParameterizedType();
                    }
                });
            } else {
                args[i] = request.readParametersAs(type);
            }
        }
        return args;
    }

    protected <T> T convertWithDefaultValue(String value, Class<T> targetType, AnnotatedElement element) {
        if (StringUtils.isBlank(value)) {
            value = this.getDefaultValue(element);
        }
        if (String.class.isAssignableFrom(targetType)) {
            return (T) value;
        }
        return JacksonUtils.convert(value, targetType);
    }

    protected <T> Collection<T> convertWithDefaultValue(List<String> value, Type type, AnnotatedElement element) {
        if (CollectionUtils.isEmpty(value)) {
            value = Collections.singletonList(this.getDefaultValue(element));
        }
        return JacksonUtils.convert(value, new TypeReference<Collection<T>>() {
            @Override
            public Type getType() {
                return type;
            }
        });
    }

    protected String getDefaultValue(AnnotatedElement element) {
        DefaultValue dv = ReflectionUtils.findAnnotation(element, DefaultValue.class);
        if (dv != null) {
            return dv.value();
        }
        return null;
    }
}
