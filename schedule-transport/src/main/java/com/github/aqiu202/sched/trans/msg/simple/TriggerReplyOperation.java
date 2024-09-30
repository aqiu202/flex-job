package com.github.aqiu202.sched.trans.msg.simple;

import com.github.aqiu202.sched.trans.msg.Operation;

import javax.annotation.Nullable;
import java.time.ZonedDateTime;

public class TriggerReplyOperation extends CommonOperation {

    private Boolean success;
    private String jobId;
    private String taskId;
    private Object result;

    private String errType;

    private String errMsg;

    public TriggerReplyOperation(boolean success, @Nullable Object result,
                                 TriggerOperationResult triggerOperationResult) {
        this.success = success;
        this.result = result;
        this.executeTime = triggerOperationResult.getExecuteTime();
        this.jobId = triggerOperationResult.getJobId();
        this.taskId = triggerOperationResult.getTaskId();
    }

    public TriggerReplyOperation() {
    }

    public Boolean getSuccess() {
        return success;
    }

    public TriggerReplyOperation setSuccess(Boolean success) {
        this.success = success;
        return this;
    }

    public String getErrMsg() {
        return errMsg;
    }

    public TriggerReplyOperation setResult(Object result) {
        this.result = result;
        return this;
    }

    public String getErrType() {
        return errType;
    }

    public void setErrType(String errType) {
        this.errType = errType;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }

    public TriggerReplyOperation fail() {
        return this.setSuccess(false);
    }

    public TriggerReplyOperation success() {
        return this.setSuccess(true);
    }

    private ZonedDateTime executeTime;
    private ZonedDateTime actualExecuteTime;

    public ZonedDateTime getActualExecuteTime() {
        return actualExecuteTime;
    }

    public void setActualExecuteTime(ZonedDateTime actualExecuteTime) {
        this.actualExecuteTime = actualExecuteTime;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public ZonedDateTime getExecuteTime() {
        return executeTime;
    }

    public TriggerReplyOperation setExecuteTime(ZonedDateTime executeTime) {
        this.executeTime = executeTime;
        return this;
    }

    public Object getResult() {
        return result;
    }

}
