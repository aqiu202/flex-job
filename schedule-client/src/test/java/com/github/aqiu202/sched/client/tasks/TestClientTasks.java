package com.github.aqiu202.sched.client.tasks;

import com.github.aqiu202.sched.client.anno.ScheduledJob;
import com.github.aqiu202.sched.client.anno.ScheduledTarget;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.task.ExecutionContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@ScheduledTarget
public class TestClientTasks {

    private static final Logger log = LoggerFactory.getLogger(TestClientTasks.class);

    //    @ScheduledJob(cron = "40 * * * * ?")
    @ScheduledJob(name = "测试任务001", cron = "1 * * * * ?", parameters = "{\"p1\": 135}")
    LocalDateTime test001(ExecutionContext context) {
        System.out.println(ExecutionContextHolder.get() == context);
        log.info("I am Test001");
        return LocalDateTime.now();
    }

    @ScheduledJob(name = "测试任务002", cron = "31 * * * * ?")
    LocalDateTime test002() {
        log.info("I am Test002");
        return LocalDateTime.now();
    }

    //    @ScheduledJob(cron = "0 * * * * ?")
    @ScheduledJob(name = "测试任务003",period = 30, periodTimeUnit = TimeUnit.SECONDS)
    LocalDateTime test003() {
        log.info("I am Test003");
        return LocalDateTime.now();
    }
}
