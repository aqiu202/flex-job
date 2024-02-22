package com.github.aqiu202.sched.core.retry;

import com.github.aqiu202.sched.core.exp.OutNumberOfTimesException;
import com.github.aqiu202.sched.core.util.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public interface RetrievableFunction<S, T> extends Function<S, T> {

    Logger log = LoggerFactory.getLogger(RetrievableFunction.class);

    @Override
    default T apply(S param) {
        try {
            return this.runOneTime(param, 1);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    default T runOneTime(S param, int currentTime) throws Exception {
        try {
            return this.getFunction().apply(param);
        } catch (Exception e) {
            if (this.canRry(e)) {
                int maxTryTimes = Math.max(0, this.getMaxTryTimes());
                if (maxTryTimes == 0) {
                    return null;
                }
                if (currentTime > maxTryTimes) {
                    throw new OutNumberOfTimesException("超出次数限制", e);
                }
                log.warn("尝试重试，最大重试次数：{}，当前重试次数：{}", maxTryTimes, currentTime);
                final long delay = this.getDelay();
                if (delay > 0) {
                    try {
                        this.getDelayTimeUnit().sleep(delay);
                    } catch (InterruptedException ex) {
                        throw new RuntimeException("线程休眠时遇到中断异常", ex);
                    }
                }
                return this.runOneTime(param, ++currentTime);
            } else {
                throw e;
            }
        }
    }

    default boolean canRry(Throwable e) {
        Collection<Class<? extends Throwable>> include = this.include();
        Collection<Class<? extends Throwable>> exclude = this.exclude();
        if (CollectionUtils.isNotEmpty(include)) {
            return this.hasAssignableFrom(include, e.getClass());
        }
        if (CollectionUtils.isNotEmpty(exclude)) {
            return !this.hasAssignableFrom(exclude, e.getClass());
        }
        return true;
    }

    default boolean hasAssignableFrom(Collection<Class<? extends Throwable>> cls,
                                      Class<? extends Throwable> clz) {
        for (Class<? extends Throwable> cl : cls) {
            if (cl.isAssignableFrom(clz)) {
                return true;
            }
        }
        return false;
    }

    @Nonnull
    Function<S, T> getFunction();

    default int getMaxTryTimes() {
        return 3;
    }

    default Collection<Class<? extends Throwable>> include() {
        return Collections.emptyList();
    }

    default Collection<Class<? extends Throwable>> exclude() {
        return Collections.emptyList();
    }

    default long getDelay() {
        return 0;
    }

    default TimeUnit getDelayTimeUnit() {
        return TimeUnit.MILLISECONDS;
    }

}
