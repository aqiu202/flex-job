package com.github.aqiu202.sched.trans.msg;

public interface Operation extends MessageBody {

    /**
     * 注册的rpc接口命令编号
     */
    int CODE_REGISTER = 1;
    /**
     * 心跳的rpc接口命令编号
     */
    int CODE_KEEPALIVE = 2;
    /**
     * 注销的rpc接口命令编号
     */
    int CODE_UNREGISTER = 3;
    /**
     * 任务调度的rpc接口命令编号
     */
    int CODE_TRIGGER = 4;
    /**
     * 任务调度反馈的rpc接口命令编号
     */
    int CODE_TRIGGER_REPLY = 5;
    /**
     * 客户端日志的rpc接口命令编号
     */
    int CODE_CLIENT_NOTIFY = 6;
    /**
     * 初始化任务的rpc接口命令编号
     */
    int CODE_INITIALIZE_TASKS = 7;
    /**
     * 客户端确认的rpc接口命令编号
     */
    int CODE_CONFIRM = 8;

    default OperationResult execute() {
        return new OperationResult().success();
    }
}
