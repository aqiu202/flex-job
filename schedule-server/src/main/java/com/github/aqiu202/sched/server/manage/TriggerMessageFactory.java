package com.github.aqiu202.sched.server.manage;

import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.trans.msg.TriggerOperationResult;

import java.util.Map;

public class TriggerMessageFactory {

    public TriggerOperationResult createMessage(ExecutionContext executionContext, Object param) {
        Map<String, Object> parameters = null;
        if (param instanceof TaskParameters) {
            parameters = ((TaskParameters) param).toMap();
        }
        return new TriggerOperationResult(
                executionContext,
                parameters
        );
    }

}
