package com.github.aqiu202.sched.core.key;

public class JobKey extends SimpleKey {
    public JobKey(String name) {
        super(name);
    }

    public JobKey(String name, String group) {
        super(name, group);
    }

    public static JobKey from(JobKeyDescriptor keyDescriptor) {
        return new JobKey(keyDescriptor.getName(), keyDescriptor.getGroup());
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private Builder() {
        }

        private String group;
        private String name;

        public Builder group(String group) {
            this.group = group;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public JobKey build() {
            return new JobKey(this.name, this.group);
        }
    }
}
