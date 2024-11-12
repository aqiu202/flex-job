package com.github.aqiu202.sched.client.anno.parser;

import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.core.key.JobKey;

import java.lang.reflect.Method;

public interface JobKeyParser extends HashKeyParser {

    JobKey parse(Method method, ScheduledJob triggerAnnotation);
}
