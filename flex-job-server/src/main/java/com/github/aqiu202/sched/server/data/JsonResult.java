package com.github.aqiu202.sched.server.data;

import jakarta.annotation.Nonnull;
import java.util.HashMap;
import java.util.Map;

public class JsonResult extends HashMap<String, Object> {

    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_TEXT_SUCCESS = "操作成功";
    private static final String DEFAULT_TEXT_ERROR = "操作失败";
    private static final int DEFAULT_CODE_SUCCESS = 0;
    private static final int DEFAULT_CODE_ERROR = 500;
    private static final String DEFAULT_KEY_DATA = "data";
    private static final String DEFAULT_KEY_MSG = "msg";
    private static final String DEFAULT_KEY_CODE = "code";
    private static final String DEFAULT_KEY_SUCC = "success";

    public JsonResult() {
    }

    public static JsonResult error() {
        return error(500, DEFAULT_TEXT_ERROR);
    }

    public static JsonResult error(String msg) {
        return error(DEFAULT_CODE_ERROR, msg);
    }

    public static JsonResult error(int code, String msg) {
        return new JsonResult().code(code).message(msg);
    }

    public static JsonResult ok(Object obj) {
        return ok().put(DEFAULT_KEY_DATA, obj);
    }

    public static JsonResult extend(Map<String, Object> result) {
        return new JsonResult().put(result);
    }

    public JsonResult put(Map<String, Object> result) {
        this.putAll(result);
        return this;
    }

    public static JsonResult ok() {
        return new JsonResult().code(DEFAULT_CODE_SUCCESS).message(DEFAULT_TEXT_SUCCESS);
    }

    public static JsonResult judge(boolean result) {
        return result ? ok() : error();
    }

    public static JsonResult judge(int count) {
        return count > 0 ? ok() : error();
    }

    public static JsonResult judge(int count, String error) {
        return count > 0 ? ok() : error(error);
    }

    public static JsonResult judge(Object obj) {
        return judge(obj, DEFAULT_TEXT_ERROR);
    }

    public static JsonResult judge(Object obj, String error) {
        return obj != null ? ok(obj) : error(error);
    }

    public JsonResult data(Object obj) {
        return this.put(DEFAULT_KEY_DATA, obj);
    }

    public JsonResult code(int code) {
        return this.put(DEFAULT_KEY_CODE, code)
                .put(DEFAULT_KEY_SUCC, code == DEFAULT_CODE_SUCCESS);
    }

    public JsonResult message(String message) {
        return this.put(DEFAULT_KEY_MSG, message);
    }

    @Nonnull
    public JsonResult put(String key, Object value) {
        super.put(key, value);
        return this;
    }

    public JsonResult(Object data, String msg) {
        this.data(data).message(msg);
    }

    public JsonResult(Object data) {
        this.data(data);
    }

    public JsonResult success() {
        return this.code(DEFAULT_CODE_SUCCESS).put(DEFAULT_KEY_SUCC, true);
    }

    public JsonResult failure() {
        return this.code(DEFAULT_CODE_ERROR).put(DEFAULT_KEY_SUCC, false);
    }

}
