package com.github.aqiu202.sched.server.data;

import java.util.List;

public class SimplePagination<T> implements Pagination<T>{

    private final List<T> rows;

    private final long total;

    public SimplePagination(List<T> rows, long total) {
        this.rows = rows;
        this.total = total;
    }

    @Override
    public List<T> getRows() {
        return rows;
    }

    @Override
    public long getTotal() {
        return total;
    }
}
