package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.trans.msg.MessageBody;
import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import com.github.aqiu202.sched.util.ClassUtils;
import com.github.aqiu202.sched.util.CollectionUtils;
import com.github.aqiu202.sched.util.ReflectionUtils;
import io.netty.channel.ChannelHandlerContext;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 服务端用于分发Rpc请求的接口，配合{@link RpcHandler}注解进行使用
 */
public interface RequestOperationHandler {

    default Method findMatchedHandler(RequestMessage msg) {
        List<Method> matchedHandlers = this.findMatchedHandlers(msg);
        return !matchedHandlers.isEmpty() ? matchedHandlers.get(0) : null;
    }

    default List<Method> findMatchedHandlers(RequestMessage msg) {
        return ReflectionUtils.getAllMethod(this.getClass())
                .stream().map(m ->
                        {
                            RpcHandler annotation = ReflectionUtils.getAnnotation(m, RpcHandler.class);
                            if (annotation != null) {
                                return new MethodHandlerPair(m, annotation);
                            }
                            return null;
                        }
                )
                .filter(pair ->
                        {
                            if (pair == null) {
                                return false;
                            }
                            RpcHandler anno = pair.getRpcHandler();
                            Class<?>[] acceptTypes = anno.acceptTypes();
                            boolean result = false;
                            MessageBody body = msg.getBody();
                            if (acceptTypes.length > 0) {
                                Class<?> bodyClass = ClassUtils.resolveClass(body.getType());
                                if (bodyClass == null) {
                                    return false;
                                }
                                for (Class<?> acceptType : acceptTypes) {
                                    if (acceptType.isAssignableFrom(bodyClass)) {
                                        result = true;
                                        break;
                                    }
                                }
                            } else {
                                // 默认全部匹配
                                result = true;
                            }
                            return result;
                        }
                )
                .sorted(Comparator.comparing(pair -> pair.getRpcHandler().order()))
                .map(MethodHandlerPair::getMethod)
                .collect(Collectors.toList());
    }

    default void process(ChannelHandlerContext ctx, RequestMessage msg) {
        List<Method> matchedHandlers = this.findMatchedHandlers(msg);
        if (CollectionUtils.isNotEmpty(matchedHandlers)) {
            for (Method matchedHandler : matchedHandlers) {
                Parameter[] parameters = matchedHandler.getParameters();
                Object[] args = new Object[parameters.length];
                MessageBody body = msg.getBody();
                for (int i = 0; i < parameters.length; i++) {
                    Parameter parameter = parameters[i];
                    Class<?> parameterType = parameter.getType();
                    if (Operation.class.isAssignableFrom(parameterType)) {
                        args[i] = body;
                    }
                    if (ChannelHandlerContext.class.isAssignableFrom(parameterType)) {
                        args[i] = ctx;
                    }
                }
                ReflectionUtils.invokeMethod(matchedHandler, this, args);
            }
        }
    }

    default int getOrder() {
        return 0;
    }
}
