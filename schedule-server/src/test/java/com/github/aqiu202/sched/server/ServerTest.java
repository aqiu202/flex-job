package com.github.aqiu202.sched.server;

import com.github.aqiu202.sched.server.manage.ServerWorker;
import com.github.aqiu202.sched.server.lb.ClientSelectors;
import org.junit.Test;

import java.time.Duration;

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

    @Test
    public void testServer() {
        ScheduleJobNettyServer server = new ScheduleJobNettyServer();
        ServerWorker worker = ServerWorker.builder().clientSelector(ClientSelectors.FAIR)
                .advanceDuration(Duration.parse("PT1S"))
//                .contextPath("/schedule")
                .build();
        server.setServerWorker(worker);
        server.start();
    }
}
