package com.github.aqiu202.sched.server.data;

import java.util.List;
import java.util.Map;

public interface DataStore<K, V> {

    void add(V entity);

    V findById(K id);

    void remove(V entity);

    default void removeById(K id) {
        V v = this.findById(id);
        if (v != null) {
            this.remove(v);
        }
    }

    List<V> getAll();

    List<V> search(int limit, Map<String, String> param);

    default Pagination<V> paging(int page, int size) {
        return this.paging(page, size, null);
    }

    Pagination<V> paging(int page, int size, Map<String, String> params);

    void save(V entity);

}
