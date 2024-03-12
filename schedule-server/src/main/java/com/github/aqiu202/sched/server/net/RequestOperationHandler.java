package com.github.aqiu202.sched.server.net;

import com.github.aqiu202.sched.trans.msg.Operation;
import com.github.aqiu202.sched.trans.msg.RequestMessage;
import com.github.aqiu202.sched.util.ReflectionUtils;
import io.netty.channel.ChannelHandlerContext;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * 服务端用于分发Rpc请求的接口，配合{@link RpcHandler}注解进行使用
 */
public interface RequestOperationHandler {

    default Method findMatchedHandler(RequestMessage msg) {
        return ReflectionUtils.getAllMethod(this.getClass())
                .stream().filter(m -> ReflectionUtils.isAnnotationPresent(m, RpcHandler.class))
                .filter(m ->
                        {
                            RpcHandler anno = ReflectionUtils.getAnnotation(m, RpcHandler.class);
                            Class<? extends Operation>[] acceptTypes = anno.acceptTypes();
                            int commandCode = msg.getHeader().getCommandCode();
                            boolean result = false;
                            if (commandCode == anno.value()) {
                                Operation body = msg.getBody();
                                if (acceptTypes.length > 0) {
                                    for (Class<? extends Operation> acceptType : acceptTypes) {
                                        if (acceptType.isAssignableFrom(body.getClass())) {
                                            result = true;
                                            break;
                                        }
                                    }
                                } else {
                                    result = true;
                                }
                            }
                            return result;
                        }
                ).findFirst().orElse(null);
    }

    default void process(ChannelHandlerContext ctx, RequestMessage msg) {
        Method matchedHandler = this.findMatchedHandler(msg);
        if (matchedHandler != null) {
            Parameter[] parameters = matchedHandler.getParameters();
            Object[] args = new Object[parameters.length];
            Operation body = msg.getBody();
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

    default int getOrder() {
        return 0;
    }
}
