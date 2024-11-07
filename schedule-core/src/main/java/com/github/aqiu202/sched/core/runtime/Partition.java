package com.github.aqiu202.sched.core.runtime;

public class Partition {

    public static final Partition ALL = new Partition(1, 1);

    public Partition() {
    }

    public Partition(int index, int total) {
        this.index = index;
        this.total = total;
    }

    private int index;

    private int total;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    @Override
    public String toString() {
        return String.format("%d/%d", index, total);
    }
}
