package com.github.aqiu202.sched.core.key;

import java.util.Objects;

public class JobKeyDescriptor implements Cloneable {

    private String name;

    private String group;

    public String getName() {
        return name;
    }

    public JobKeyDescriptor setName(String name) {
        this.name = name;
        return this;
    }

    public String getGroup() {
        return group;
    }

    public JobKeyDescriptor setGroup(String group) {
        this.group = group;
        return this;
    }

    @Override
    public String toString() {
        return "KeyDescriptor{" +
                "name='" + name + '\'' +
                ", group='" + group + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JobKeyDescriptor that = (JobKeyDescriptor) o;
        return Objects.equals(name, that.name) && Objects.equals(group, that.group);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, group);
    }

    @Override
    public JobKeyDescriptor clone() {
        try {
            return (JobKeyDescriptor) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

}
