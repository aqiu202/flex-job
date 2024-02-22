package com.github.aqiu202.sched.client;

import com.github.aqiu202.sched.client.scan.TaskScanner;
import com.github.aqiu202.sched.trans.http.HttpNettyClient;
import com.github.aqiu202.sched.core.job.Job;
import com.github.aqiu202.sched.core.schedule.LocaleScheduler;
import com.github.aqiu202.sched.core.schedule.Task;
import com.github.aqiu202.sched.trans.server.IPAddress;
import io.netty.handler.codec.http.*;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Unit test for simple ScheduleNettyClient.
 */
public class ClientTest {
    /**
     * Rigorous Test :-)
     */
    @Test
    public void shouldAnswerWithTrue() {
        assertTrue(true);
    }


    @Test
    public void testClient() {
        TaskScanner taskScanner = new TaskScanner();
        ScheduleNettyClient client = new ScheduleNettyClient("test001");
        List<Job<?>> jobs = taskScanner.scanForJobs("com.github.aqiu202.sched.client.tasks");
        client.addJobs(jobs);
        List<Task<?>> tasks = taskScanner.scan("com.github.aqiu202.sched.client.tasks");
        client.addInitializedTasks(tasks);
        IPAddress serverAddress = new IPAddress();
//        serverAddress.setHost("fe80::5a53:ced8:2155:9113");
        client.connect(serverAddress);
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testClient2() {
        TaskScanner taskScanner = new TaskScanner();
        ScheduleNettyClient client = new ScheduleNettyClient("test002");
        client.setWeight(4);
        List<Job<?>> jobs = taskScanner.scanForJobs("com.github.aqiu202.sched.client.tasks");
        client.addJobs(jobs);
        List<Task<?>> tasks = taskScanner.scan("com.github.aqiu202.sched.client.tasks");
        client.addInitializedTasks(tasks);
        client.connect(new IPAddress());
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testClient3() {
        TaskScanner taskScanner = new TaskScanner();
        ScheduleNettyClient client = new ScheduleNettyClient("test003");
        List<Job<?>> jobs = taskScanner.scanForJobs("com.github.aqiu202.sched.client.tasks");
        client.addJobs(jobs);
//        client.setWeight(0);
        client.connect(new IPAddress());
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testHttpClient1() throws Exception {
        HttpNettyClient httpClient = new HttpNettyClient();
        httpClient.setMaxConnections(4);
        DefaultFullHttpRequest httpRequest = new DefaultFullHttpRequest(HttpVersion.HTTP_1_1, HttpMethod.GET,
                "http://127.0.0.1:9099/apis/jobs");
        httpRequest.headers().set(HttpHeaderNames.CONTENT_TYPE, HttpHeaderValues.APPLICATION_JSON);
        FullHttpResponse response = httpClient.request(httpRequest);
        System.out.println(response.content().toString(StandardCharsets.UTF_8));
        System.out.println("success!");
    }

    @Test
    public void testTaskScanner() throws InterruptedException {
        TaskScanner taskScanner = new TaskScanner();
//        taskScanner.setClockProvider(OffsetClockProvider.of(Duration.of(2, ChronoUnit.SECONDS)));
        String packageName = "com.github.aqiu202.sched.core.tasks";
        LocaleScheduler localeScheduler = new LocaleScheduler();
        taskScanner.scanAndStart(packageName, localeScheduler);
        Thread.currentThread().join();
    }

    private void runInNewThread(Runnable runnable) {
        new Thread(runnable).start();
    }

//    private static void testPythonExec() {
//        try (PythonInterpreter pythonInterpreter = new PythonInterpreter()) {
//            String scriptText = "import httplib\n" +
//                    "conn = httplib.HTTPConnection(\"www.baidu.com\")\n" +
//                    "conn.request(\"GET\", \"/\")\n" +
//                    "res = conn.getresponse()\n" +
//                    "print(res.read())";
//            pythonInterpreter.exec(scriptText);
//        }
//    }
//    private static void testJavaScriptExec() throws ScriptException {
//        ScriptEngineManager manager = new ScriptEngineManager();
//        ScriptEngine engine = manager.getEngineByName("javascript");
//        engine.eval("function greet(name) { print('Hello, ' + name) }");
//        engine.eval("greet('Aqiu')");
//    }
//    private static void testGroovyExec() throws InstantiationException, IllegalAccessException, ScriptException, NoSuchMethodException {
//        GroovyScriptEngineFactory scriptEngineFactory = new GroovyScriptEngineFactory();
//        ScriptEngine scriptEngine = scriptEngineFactory.getScriptEngine();
//        String groovy = " def call(int a,int b) { " +
//                "   return a + b " +
//                "}";
//        scriptEngine.eval(groovy);
//        Object result = ((Invocable) scriptEngine).invokeFunction("call",new Object[] {1,2});
////        GroovyClassLoader loader = new GroovyClassLoader();
////        Class scriptClass = loader.parseClass(groovy);
////        GroovyObject scriptInstance = (GroovyObject)scriptClass.newInstance();
////        Object result = scriptInstance.invokeMethod("call",new Object[] {1,2});
//        System.out.println("Groovy result=" + result);
//    }
//    public static void main(String[] args) throws Exception {
//        testGroovyExec();
//    }
}
