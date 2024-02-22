package com.github.aqiu202.sched.client.reflect.invoke;

import javax.annotation.Nullable;

public interface MethodInvoker {

    Object invoke(@Nullable Object target, Object... args);
}
