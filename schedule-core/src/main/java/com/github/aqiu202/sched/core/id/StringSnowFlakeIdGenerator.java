package com.github.aqiu202.sched.core.id;

import javax.annotation.Nonnull;

/**
 * <pre>SnowFlakeIdGenerator</pre>
 *
 * @author aqiu 2020/12/2 15:09
 **/
public class StringSnowFlakeIdGenerator implements IdGenerator<String> {

    private final SnowFlakeIdGenerator snowFlakeIdGenerator = new SnowFlakeIdGenerator();

    @Nonnull
    @Override
    public String nextId() {
        return String.valueOf(this.snowFlakeIdGenerator.nextId());
    }
}
