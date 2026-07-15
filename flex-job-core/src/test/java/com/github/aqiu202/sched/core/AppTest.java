package com.github.aqiu202.sched.core;


import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.job.JobFunction;
import com.github.aqiu202.sched.core.job.SimpleJob;
import com.github.aqiu202.sched.core.runtime.ExecutionContext;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.schedule.LocaleSchedulerFactory;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.schedule.Scheduler;
import com.github.aqiu202.sched.core.schedule.SchedulerFactory;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.trigger.CronTrigger;
import com.github.aqiu202.sched.core.trigger.SimpleTrigger;
import com.github.aqiu202.sched.core.trigger.Trigger;
import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertTrue;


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

    /**
     * 测试定时任务调度
     */
    @Test
    public void testScheduler() throws InterruptedException {
        this.testWholeTask();
        // 阻塞主线程，查看定时任务执行情况
        Thread.currentThread().join();
    }

    private void testWholeTask() throws InterruptedException {
        // 构造调度工厂
        SchedulerFactory<Scheduler> schedulerFactory = new LocaleSchedulerFactory();
        // 设置时钟偏移
//        schedulerFactory.setClockProvider(OffsetClockProvider.of(Duration.of(5, ChronoUnit.SECONDS)));
        // 创建调度器
        Scheduler scheduler = schedulerFactory.create();
        // 构造触发策略
        Trigger trigger = CronTrigger.builder()
                .cron("3/10 * * * * ?")
                .build();
//        SimpleEnumTrigger enumTrigger = SimpleEnumTrigger.builder()
//                .dateTimes(LocalDateTime.of(2023, 11, 13, 10, 38, 3),
//                        LocalDateTime.of(2023, 11, 13, 10, 37, 45),
//                        LocalDateTime.of(2023, 11, 13, 10, 37, 33)).build();
        // 无入参和返回值的逻辑
        Runnable runnable = () -> {
            System.out.printf("执行时间：%s%n", LocalDateTime.now());
        };
        // 有入参无返回值的逻辑
        Consumer<ExecutionContext> consumer = (context) -> {
            System.out.printf("执行ID：%s，计划执行时间：%s%n",
                    context.getExecutionId(),
                    context.getExecutionTime()
                            .withZoneSameInstant(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")));
            System.out.printf("实际执行时间：%s%n", LocalDateTime.now());
        };
        // 有入参和返回值的逻辑
        JobFunction<Object> jobFunction = (context) -> {
            System.out.printf("执行ID：%s，计划执行时间：%s%n",
                    context.getExecutionId(),
                    context.getExecutionTime()
                            .withZoneSameInstant(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")));
            LocalDateTime now = LocalDateTime.now();
            System.out.printf("实际执行时间：%s%n", now);
            return now;
        };
        // 构造Job
        Job<Object> job = SimpleJob.builder()
                .key("Jtest")
//                .runnable(runnable)
//                .consumer(consumer)
                .function(jobFunction)
                .description("测试Job")
                .build();
        ScheduleTask<?,?> scheduleTask = scheduler.schedule(job, trigger);
        String taskId = scheduleTask.getId();
        System.out.printf("定时任务安排成功，任务ID：%s%n", taskId);
        // 20秒后暂停改该任务
        Thread.currentThread().join(20000);
        scheduler.pause(taskId);
        // 10秒钟后恢复该任务
        Thread.currentThread().join(10000);
        scheduler.resume(taskId);
        // 以特定的参数直接触发任务执行
        TaskParameters taskParameters = new TaskParameters();
        taskParameters.set("p1", "100");
        scheduler.trigger(taskId);
        // 修改任务名称、触发策略和任务参数
        TaskDescriptor td = new TaskDescriptor();
        td.setId(taskId);
        td.setName("New Task Name");
        TriggerDescriptor tgd = SimpleTrigger.builder()
                .period(5, TimeUnit.SECONDS)
                .build().toTriggerDescriptor();
        scheduler.modify(td, tgd, taskParameters.toMap());
        //20秒后取消并移除该任务
        Thread.currentThread().join(20000);
        scheduler.remove(taskId, false);
        System.out.println("任务已经关闭");
    }

}
