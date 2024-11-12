package com.github.aqiu202.sched.server.data;

public interface TaskRecordStore extends DataStore<Long, TaskRecord> {

    /**
     * 是否支持记录查询
     * @return 是否支持记录查询
     */
    default boolean supportQuery() {
        return false;
    }
}
