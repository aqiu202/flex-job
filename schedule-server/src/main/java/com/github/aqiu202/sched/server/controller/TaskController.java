package com.github.aqiu202.sched.server.controller;

import com.github.aqiu202.flex.server.http.SseSessionContext;
import com.github.aqiu202.sched.server.data.*;
import com.github.aqiu202.sched.server.task.TaskManager;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;
import com.github.aqiu202.sched.server.util.DateTimeUtils;
import com.github.aqiu202.flex.util.JacksonUtils;
import com.github.aqiu202.flex.util.StringUtils;
import com.github.aqiu202.sched.server.manage.ServerTaskManager;

import javax.inject.Named;
import javax.ws.rs.*;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Named
@Path("apis")
public class TaskController {

    private static final ExecutorService triggerExecutor = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() * 2);

    public TaskController(ServerTaskManager serverTaskManager,
                          TaskManager taskManager,
                          SseSessionContext sseSessionContext,
                          TaskRecordStore taskRecordStore) {
        this.serverTaskManager = serverTaskManager;
        this.taskManager = taskManager;
        this.sseSessionContext = sseSessionContext;
        this.taskRecordStore = taskRecordStore;
    }

    private final ServerTaskManager serverTaskManager;
    private final TaskManager taskManager;
    private final SseSessionContext sseSessionContext;
    private final TaskRecordStore taskRecordStore;

    @GET
    @Path("tasks")
    public JsonResult tasks(
            @QueryParam("offset") @DefaultValue("0") int offset,
            @QueryParam("limit") @DefaultValue("10") int limit, Map<String, String> params) {
        return JsonResult.ok(
                        this.taskManager.paging(offset / limit + 1, limit, params))
                .put("supportQuery", taskRecordStore.supportQuery());
    }

    @POST
    @Path("tasks/trigger/{taskId}")
    public JsonResult triggerTask(@PathParam("taskId") String taskId, @BeanParam Map<String, Object> parameters) {
        triggerExecutor.submit(() -> this.serverTaskManager.triggerById(taskId, new TaskParameters(parameters)));
        this.taskRecordStore.add(this.buildTaskRecord(taskId, RecordType.TASK_TRIGGER, null));
        this.sseSessionContext.sendMessage(taskId, String.format("%s: 任务[%s]被手动触发", DateTimeUtils.nowString(), taskId));
        return JsonResult.ok();
    }

    @POST
    @Path("tasks/create")
    public JsonResult createTask(@BeanParam NewTask newTask) {
        String jobId = newTask.getJobId();
        if (StringUtils.isBlank(jobId)) {
            throw new IllegalArgumentException("参数jobId不能为空");
        }
        TriggerDescriptor tgd = newTask.getTrigger();
        if (StringUtils.isBlank(tgd.getCron()) && tgd.getPeriod() <= 0) {
            throw new IllegalArgumentException("无效的触发策略");
        }
        this.serverTaskManager.createTask(newTask);
        return JsonResult.ok();
    }

    @POST
    @Path("tasks/pause/{taskId}")
    public JsonResult pauseTask(@PathParam("taskId") String taskId) {
        boolean result = this.serverTaskManager.pauseById(taskId);
        TaskRecord taskRecord = this.buildTaskRecord(taskId, RecordType.TASK_PAUSE, String.valueOf(result));
        this.taskRecordStore.add(taskRecord);
        this.sseSessionContext.sendMessage(taskId, String.format("%s: 任务[%s]暂停", DateTimeUtils.nowString(), taskId));
        return JsonResult.judge(result);
    }

    @POST
    @Path("tasks/resume/{taskId}")
    public JsonResult resumeTask(@PathParam("taskId") String taskId) {
        boolean result = this.serverTaskManager.resumeById(taskId);
        TaskRecord taskRecord = this.buildTaskRecord(taskId, RecordType.TASK_RESUME, String.valueOf(result));
        this.taskRecordStore.add(taskRecord);
        this.sseSessionContext.sendMessage(taskId, String.format("%s: 任务[%s]恢复", DateTimeUtils.nowString(), taskId));
        return JsonResult.judge(result);
    }

    @POST
    @Path("tasks/remove/{taskId}")
    public JsonResult removeTask(@PathParam("taskId") String taskId) {
        boolean result = this.serverTaskManager.removeById(taskId);
        this.sseSessionContext.sendMessage(taskId, String.format("%s: 任务[%s]被删除", DateTimeUtils.nowString(), taskId));
        return JsonResult.judge(result);
    }

    @POST
    @Path("tasks/modify")
    public JsonResult modifyTask(@BeanParam ModifyTask modifyTask) {
        String taskId = modifyTask.getTaskId();
        TaskDescriptor td = this.serverTaskManager.findTaskById(taskId);
        if (td == null) {
            throw new IllegalArgumentException(String.format("任务不存在[%s]", taskId));
        }
        String taskName = modifyTask.getTaskName();
        if (StringUtils.isNotBlank(taskName)) {
            td.setName(taskName);
        }
        Map<String, Object> taskParam = null;
        String param = modifyTask.getParam();
        if (StringUtils.isNotBlank(param)) {
            taskParam = JacksonUtils.toObject(param, Map.class);
        }
        this.serverTaskManager.modifyTask(td, modifyTask.getTrigger(), taskParam);
        TaskRecord taskRecord = new TaskRecord(td, RecordType.TASK_MODIFY);
        this.taskRecordStore.add(taskRecord);
        this.sseSessionContext.sendMessage(taskId, String.format("%s: 任务[%s]更新", DateTimeUtils.nowString(), taskId));
        return JsonResult.ok();
    }

    @POST
    @Path("tasks/pauseAll")
    public JsonResult pauseAllTask() {
        this.serverTaskManager.pauseAll();
        this.sseSessionContext.broadcastMessage(String.format("%s: 任务暂停", DateTimeUtils.nowString()));
        return JsonResult.ok();
    }

    @POST
    @Path("tasks/resumeAll")
    public JsonResult resumeAllTask() {
        this.serverTaskManager.resumeAll();
        this.sseSessionContext.broadcastMessage(String.format("%s: 任务恢复", DateTimeUtils.nowString()));
        return JsonResult.ok();
    }

    @GET
    @Path("tasks/record")
    public JsonResult getTaskRecord(@QueryParam("offset") @DefaultValue("0") int offset,
                                    @QueryParam("limit") @DefaultValue("10") int limit, Map<String, String> params) {
        Pagination<TaskRecord> paging = this.taskRecordStore.paging(offset / limit + 1, limit, params);
        return JsonResult.ok(paging);
    }

    protected TaskDescriptor findTaskById(String taskId) {
        return this.serverTaskManager.findTaskById(taskId);
    }
    protected TaskRecord buildTaskRecord(String taskId, RecordType type, String result) {
        TaskDescriptor task = this.findTaskById(taskId);
        return new TaskRecord(task, type, result);
    }

}
