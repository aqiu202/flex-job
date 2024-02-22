package com.github.aqiu202.sched.core;


import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.SimpleJob;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.schedule.LocaleSchedulerFactory;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.schedule.Scheduler;
import com.github.aqiu202.sched.core.schedule.SchedulerFactory;
import com.github.aqiu202.sched.core.trigger.CronTrigger;
import com.github.aqiu202.sched.core.trigger.Trigger;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

import static org.junit.Assert.assertTrue;

/**
 * Unit test for simple App.
 */
public class AppTest {
    /**
     * Rigorous Test :-)
     */
    @Test
    public void shouldAnswerWithTrue() {
        assertTrue(true);
    }

    @Test
    public void testScheduler() throws InterruptedException {
        this.testWholeTask();
        Thread.currentThread().join();
    }

    private void testWholeTask() {
        SchedulerFactory<Scheduler> schedulerFactory = new LocaleSchedulerFactory();
//        schedulerFactory.setClockProvider(OffsetClockProvider.of(Duration.of(5, ChronoUnit.SECONDS)));
        Scheduler scheduler = schedulerFactory.create();
        Trigger trigger = CronTrigger.builder()
                .cron("3/10 * * * * ?")
                .build();
//        SimpleEnumTrigger enumTrigger = SimpleEnumTrigger.builder()
//                .dateTimes(LocalDateTime.of(2023, 11, 13, 10, 38, 3),
//                        LocalDateTime.of(2023, 11, 13, 10, 37, 45),
//                        LocalDateTime.of(2023, 11, 13, 10, 37, 33)).build();
        Runnable runnable = () -> {
            System.out.printf("执行时间：%s%n", LocalDateTime.now());
        };
        Consumer<ExecutionContext> consumer = (context) -> {
            System.out.printf("执行ID：%s，计划执行时间：%s%n",
                    context.getExecutionId(),
                    context.getExecutionTime()
                            .withZoneSameInstant(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")));
            System.out.printf("实际执行时间：%s%n", LocalDateTime.now());
        };
        Job<Object> job = SimpleJob.builder()
                .key("Jtest")
//                .runnable(runnable)
                .consumer(consumer)
                .description("测试Job")
                .build();
        ScheduleTask<?> scheduleTask = scheduler.schedule(job, trigger);
        System.out.printf("定时任务安排成功，任务ID：%s%n", scheduleTask.getId());
    }

}
