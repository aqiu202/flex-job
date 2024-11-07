package com.github.aqiu202.sched.client.tasks;

import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.client.anno.ScheduledTarget;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.task.ExecutionContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 标识该类是一个定时任务配置类
 */
@ScheduledTarget
public class TestClientTasks {

    private static final Logger log = LoggerFactory.getLogger(TestClientTasks.class);

    /**
     * 测试任务001 每分钟执行一次
     * @param context 执行上下文
     */
    @ScheduledJob(name = "测试任务001", cron = "1 * * * * ?", parameters = "{\"p1\": 135}")
    LocalDateTime test001(ExecutionContext context) {
        System.out.printf("partition:[%s]%n", context.getPartition());
        log.info("I am Test001");
        return LocalDateTime.now();
    }

    /**
     * 测试任务002 每分钟执行一次
     */
    @ScheduledJob(name = "测试任务002", cron = "31 * * * * ?")
    LocalDateTime test002() {
        log.info("I am Test002");
        return LocalDateTime.now();
    }

    /**
     * 测试任务003 每30秒执行一次
     */
    @ScheduledJob(name = "测试任务003",period = 30, periodTimeUnit = TimeUnit.SECONDS)
    LocalDateTime test003() {
        log.info("I am Test003");
        return LocalDateTime.now();
    }
}
