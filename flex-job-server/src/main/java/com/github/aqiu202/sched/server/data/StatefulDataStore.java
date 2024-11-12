package com.github.aqiu202.sched.server.data;

public interface StatefulDataStore<ID,K,V> extends DataStore<ID, V>, KeyDataStore<K, V> {

    void inactive(V entity);

    default void inactiveById(ID id) {
        V v = this.findById(id);
        if(v != null) {
            this.inactive(v);
        }
    }
}
