package com.github.aqiu202.sched.server.data;

import java.util.List;

public interface Pagination<T> {

    List<T> getRows();

    long getTotal();
}
