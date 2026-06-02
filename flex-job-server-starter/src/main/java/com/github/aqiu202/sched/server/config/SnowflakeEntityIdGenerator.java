package com.github.aqiu202.sched.server.config;

import com.github.aqiu202.flex.core.id.SnowFlakeIdGenerator;
import org.hibernate.HibernateException;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

import java.io.Serializable;

public class SnowflakeEntityIdGenerator implements IdentifierGenerator {

    private static final SnowFlakeIdGenerator SNOW_FLAKE_ID_GENERATOR = new SnowFlakeIdGenerator();

    @Override
    public Serializable generate(SharedSessionContractImplementor session, Object object)
            throws HibernateException {
        return SNOW_FLAKE_ID_GENERATOR.nextId();
    }

}
