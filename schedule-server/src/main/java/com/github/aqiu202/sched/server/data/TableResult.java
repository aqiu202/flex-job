package com.github.aqiu202.sched.server.data;

import java.util.List;

public class TableResult<T> {
    public TableResult() {
    }

    public TableResult(Pagination<T> pagination) {
        this.data = pagination.getRows();
        this.total = pagination.getTotal();
    }
    public static <T> TableResult<T> of(Pagination<T> pagination) {
        return new TableResult<>(pagination);
    }
    private int code;

    private String msg;

    private Long total;

    private List<T> data;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }
}
