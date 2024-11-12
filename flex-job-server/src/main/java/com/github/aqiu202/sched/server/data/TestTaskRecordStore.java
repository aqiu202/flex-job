package com.github.aqiu202.sched.server.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 仅供测试用
 */
public class TestTaskRecordStore implements TaskRecordStore{
    @Override
    public void add(TaskRecord entity) {

    }

    @Override
    public TaskRecord findById(Long id) {
        return null;
    }

    @Override
    public void remove(TaskRecord entity) {

    }

    @Override
    public List<TaskRecord> getAll() {
        return new ArrayList<>();
    }

    @Override
    public List<TaskRecord> search(int limit, Map<String, String> param) {
        return new ArrayList<>();
    }

    @Override
    public Pagination<TaskRecord> paging(int page, int size, Map<String, String> params) {
        return new SimplePagination<>(new ArrayList<>(), 0);
    }

    @Override
    public void save(TaskRecord entity) {

    }
}
