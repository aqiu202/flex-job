package com.github.aqiu202.sched.server;

import com.github.aqiu202.sched.server.config.ScheduleServerConfiguration;
import com.github.aqiu202.sched.server.controller.TaskController;
import com.github.aqiu202.sched.server.manage.ServerWorker;
import com.github.aqiu202.sched.server.lb.ClientSelectors;
import org.junit.Test;

import java.time.Duration;
import java.util.Collections;

import static org.junit.Assert.assertTrue;

/**
 * Unit test for simple ScheduleJobNettyServer.
 */
public class ServerTest {
    /**
     * Rigorous Test :-)
     */
    @Test
    public void shouldAnswerWithTrue() {
        assertTrue(true);
    }

    /**
     * 测试服务端启动
     */
    @Test
    public void testServer() {
        ScheduleServerConfiguration config = new ScheduleServerConfiguration();
        config.setScanPackages(Collections.singletonList(TaskController.class.getPackage().getName()));
        // 声明服务端
        ScheduleJobServer server = new ScheduleJobServer(config);
        ServerWorker worker = ServerWorker.builder()
                // 设置服务端的复杂均衡模式为公平竞争（根据延迟，选择延迟低的客户端下发任务）
                .clientSelector(ClientSelectors.FAIR)
                // 启用预下派模式，提前1秒下派任务，防止网络延迟导致任务下派延迟
                .advanceDuration(Duration.parse("PT1S"))
                // 设置服务端HTTP服务的根路径，默认为"/"
//                .contextPath("/schedule")
                .build();
        server.setServerWorker(worker);
        // 启动服务端
        server.start();
    }
}
