package com.github.aqiu202.sched.server.data;

/**
 * 记录类型
 */
public enum RecordType {

    TASK_EXECUTION(1, "任务执行记录"),
    TASK_RESULT(2, "任务执行结果"),
    TASK_PAUSE(3, "任务暂停"),
    TASK_RESUME(4, "任务恢复"),
    TASK_MODIFY(5, "任务更新"),
    TASK_TRIGGER(6, "任务手动触发"),
    CLIENT_LOG(7, "客户端日志"),
    TASK_INACTIVE(8, "任务不可用"),
    TASK_ACTIVE(9, "任务可用");

    private final int code;
    private final String description;

    RecordType(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
