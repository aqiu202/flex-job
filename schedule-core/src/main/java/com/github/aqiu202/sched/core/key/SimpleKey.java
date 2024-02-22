package com.github.aqiu202.sched.core.key;

import java.util.Objects;

public class SimpleKey implements Key {

    private final String name;

    private final String group;

    public SimpleKey(String name) {
        this(name, null);
    }

    public SimpleKey(String name, String group) {
        this.name = name;
        this.group = group;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getGroup() {
        return group;
    }

    public JobKeyDescriptor toKeyDescriptor() {
        return new JobKeyDescriptor().setName(this.name).setGroup(this.group);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SimpleKey simpleKey = (SimpleKey) o;
        return name.equals(simpleKey.name) && Objects.equals(group, simpleKey.group);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, group);
    }

    @Override
    public String toString() {
        return "SimpleKey{" +
                "name='" + name + '\'' +
                ", group='" + group + '\'' +
                '}';
    }
}
