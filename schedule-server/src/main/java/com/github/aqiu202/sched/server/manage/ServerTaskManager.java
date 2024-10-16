package com.github.aqiu202.sched.server.manage;

import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.flex.util.JacksonUtils;
import com.github.aqiu202.flex.util.StringUtils;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.job.ServerTaskFunction;
import com.github.aqiu202.sched.core.key.JobKeyDescriptor;
import com.github.aqiu202.sched.core.runtime.SimpleExecutionContext;
import com.github.aqiu202.sched.core.runtime.TaskParameters;
import com.github.aqiu202.sched.core.schedule.ScheduleTask;
import com.github.aqiu202.sched.core.schedule.SchedulerManager;
import com.github.aqiu202.sched.core.schedule.SimpleSchedulerManager;
import com.github.aqiu202.sched.core.task.SimpleTaskContext;
import com.github.aqiu202.sched.core.task.TaskContext;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.sched.core.trigger.TriggerDescriptor;
import com.github.aqiu202.sched.server.client.ClientChannelSelector;
import com.github.aqiu202.sched.server.client.ClientManager;
import com.github.aqiu202.sched.server.client.ClientSelector;
import com.github.aqiu202.sched.server.client.SimpleClientChannelSelector;
import com.github.aqiu202.sched.server.data.NewTask;
import com.github.aqiu202.sched.server.data.RecordType;
import com.github.aqiu202.sched.server.data.TaskRecord;
import com.github.aqiu202.sched.server.data.TaskRecordStore;
import com.github.aqiu202.sched.server.job.JobManager;
import com.github.aqiu202.sched.server.job.ServerJob;
import com.github.aqiu202.sched.server.lb.ClientSelectors;
import com.github.aqiu202.sched.server.schedule.ServerScheduler;
import com.github.aqiu202.sched.server.schedule.ServerSchedulerFactory;
import com.github.aqiu202.sched.server.task.TaskManager;
import com.github.aqiu202.sched.trans.msg.InitializeTask;
import com.github.aqiu202.sched.trans.msg.TriggerOperationResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class ServerTaskManager {

    private static final Logger log = LoggerFactory.getLogger(ServerTaskManager.class);
    private final SchedulerManager<ServerScheduler> schedulerManager = new SimpleSchedulerManager<>();
    private TaskManager taskManager = new TaskManager();
    private JobManager jobManager = new JobManager();
    private ClientManager clientManager = new ClientManager();
    private ServerSchedulerFactory schedulerFactory;
    private ClientChannelSelector clientChannelSelector;
    private TriggerMessageFactory triggerMessageFactory;
    private TaskCallableFactory taskCallableFactory;
    private TaskRecordStore taskRecordStore;
    public static final String DEFAULT_JOB_GROUP = "JOB_GROUP";
    private ClientSelector clientSelector = ClientSelectors.POLLING;

    public TaskManager getTaskManager() {
        return taskManager;
    }

    public void setTaskManager(TaskManager taskManager) {
        this.taskManager = taskManager;
    }

    public JobManager getJobManager() {
        return jobManager;
    }

    public void setJobManager(JobManager jobManager) {
        this.jobManager = jobManager;
    }

    public ClientManager getClientManager() {
        return clientManager;
    }

    public void setClientManager(ClientManager clientManager) {
        this.clientManager = clientManager;
    }

    public SchedulerManager<ServerScheduler> getSchedulerManager() {
        return schedulerManager;
    }

    public void setSchedulerFactory(ServerSchedulerFactory schedulerFactory) {
        this.schedulerFactory = schedulerFactory;
    }

    public ServerSchedulerFactory getSchedulerFactory() {
        return schedulerFactory;
    }

    public TaskRecordStore getTaskRecordStore() {
        return taskRecordStore;
    }

    public void setTaskRecordStore(TaskRecordStore taskRecordStore) {
        this.taskRecordStore = taskRecordStore;
    }

    public void setTaskCallableFactory(TaskCallableFactory taskCallableFactory) {
        this.taskCallableFactory = taskCallableFactory;
    }

    public TriggerMessageFactory getTriggerMessageFactory() {
        if (triggerMessageFactory == null) {
            this.triggerMessageFactory = new TriggerMessageFactory();
        }
        return triggerMessageFactory;
    }

    public void setTriggerMessageFactory(TriggerMessageFactory triggerMessageFactory) {
        this.triggerMessageFactory = triggerMessageFactory;
    }

    public TaskCallableFactory getTaskCallableFactory() {
        if (this.taskCallableFactory == null) {
            this.taskCallableFactory = this.buildTaskCallableFactory(this.getTriggerMessageFactory());
        }
        return taskCallableFactory;
    }

    protected TaskCallableFactory buildTaskCallableFactory(TriggerMessageFactory tmf) {
        return new SimpleTaskCallableFactory(
                tmf,
                this.getClientChannelSelector(),
                this.getTaskRecordStore());
    }

    public void setClientSelector(ClientSelector clientSelector) {
        this.clientSelector = clientSelector;
    }

    public ClientSelector getClientSelector() {
        return clientSelector;
    }

    public ClientChannelSelector getClientChannelSelector() {
        if (clientChannelSelector == null) {
            this.clientChannelSelector = new SimpleClientChannelSelector(this.getClientManager(), this.getClientSelector());
        }
        return clientChannelSelector;
    }

    public void addJob(JobDescriptor jobDescriptor) {
        this.getJobManager().add(jobDescriptor);
    }

    /**
     * 手动添加任务
     *
     * @param task 任务信息
     */
    public void createTask(NewTask task) {
        String jobId = task.getJobId();
        JobDescriptor jd = this.getJobManager().findById(jobId);
        if (jd == null) {
            throw new RuntimeException(String.format("Job[%s]不存在", jobId));
        }
        TaskDescriptor td = new TaskDescriptor(jd, task.getTrigger(), task.getParam());
        this.getTaskManager().add(td);
        td.setName(task.getTaskName());
        this.scheduleTask(td);
    }

    /**
     * 添加客户端需要初始化的任务
     *
     * @param task 任务信息
     */
    public void createInitializeTask(InitializeTask task) {
        String jobId = task.getJobId();
        JobDescriptor jd = this.getJobManager().findById(jobId);
        if (jd == null) {
            throw new RuntimeException(String.format("Job[%s]不存在", jobId));
        }
        TaskDescriptor td = new TaskDescriptor(jd, task.getTrigger(), task.getParameters());
        if (this.getTaskManager().addInitializeTask(td)) {
            this.scheduleTask(td);
        } else {
            log.debug("其他客户端已经初始化该任务：{}，不需要重新排程", jd);
        }
    }

    public void scheduleTask(TaskDescriptor td) {
        JobDescriptor jd = td.getJob();
        TriggerDescriptor tgd = td.getTrigger();
        ServerScheduler scheduler = this.buildScheduler(jd);
        log.debug("添加任务并排程：{}", td);
        ServerTaskFunction serverTaskCallable = this.createServerTaskCallable(new SimpleTaskContext(td));
        scheduler.schedule(new ServerJob(jd, serverTaskCallable), tgd.toTrigger());
        // 排程后，设置任务状态为正常
        td.setPaused(false);
        td.setValid(true);
        td.setAvailable(true);
        this.getTaskManager().sync(td);
    }

    public void activeTaskByJobId(String jobId) {
        List<TaskDescriptor> tds = this.getTaskManager().findByJobId(jobId);
        for (TaskDescriptor td : tds) {
            if (!td.isAvailable()) {
                this.activeTask(td);
            }
        }
    }

    public void inactiveAllTasks() {
        Collection<ServerScheduler> schedulers = this.schedulerManager.getAllSchedulers();
        for (ServerScheduler scheduler : schedulers) {
            scheduler.shutdown();
        }
        TaskManager tm = this.getTaskManager();
        tm.inactiveAllTasks();
    }

    public void inactiveAllJobs() {
        JobManager jm = this.getJobManager();
        jm.getJobStore().inactiveAll();
    }

    public void activeTask(TaskDescriptor td) {
        String taskId = td.getId();
        log.debug("正在将任务[{}:{}]的可用状态恢复为可用", taskId, td.isAvailable());
        JobDescriptor jd = td.getJob();
        TriggerDescriptor tgd = td.getTrigger();
        ServerScheduler scheduler = this.buildScheduler(jd);
        log.debug("调度引擎添加任务：{}-{}", taskId, td.getTrigger());
        ServerTaskFunction serverTaskCallable = this.createServerTaskCallable(new SimpleTaskContext(td));
        ScheduleTask<?> task = scheduler.schedule(new ServerJob(jd, serverTaskCallable), tgd.toTrigger(), false);
        boolean paused = td.isPaused();
        if (paused) {
            log.debug("任务[{}]处于暂停状态，可以在管理页面进行恢复", td);
            task.pause();
        }
        boolean valid = td.isValid();
        if (!valid) {
            log.debug("任务[{}]处于过期状态，可以在管理页面修改调度策略以恢复任务的正常调度", td);
            task.invalid();
        }
        this.getTaskRecordStore().add(this.buildTaskRecord(taskId, RecordType.TASK_ACTIVE, null));
        if (!paused && valid) {
            log.debug("任务处于可调度状态，开始进行调度：{}", td);
            scheduler.start(taskId);
        }
        // 排程后，设置任务状态为正常
        this.taskManager.activeTask(td);
    }

    private ServerScheduler buildScheduler(JobDescriptor jd) {
        String group = this.extractGroupName(jd);
        ServerScheduler scheduler;
        synchronized (this.schedulerManager) {
            if (this.schedulerManager.contains(group)) {
                log.debug("分组：{}的定时任务执行引擎已经存在，不需要再创建", group);
                scheduler = this.schedulerManager.getScheduler(group);
            } else {
                log.debug("分组：{}的定时任务执行引擎不存在，开始创建", group);
                scheduler = this.schedulerFactory.create();
                this.schedulerManager.register(group, scheduler);
            }
        }
        return scheduler;
    }

    public ServerTaskFunction createServerTaskCallable(TaskContext taskContext) {
        return this.getTaskCallableFactory().createCallable(taskContext);
    }

    /**
     * 客户端未执行的任务重新排程
     *
     * @param tor 未执行的任务信息
     */
    public void reScheduleUnExecutedTask(TriggerOperationResult tor) {
        JobDescriptor jd = tor.getJob();
        if (jd != null) {
            ServerScheduler scheduler = this.findScheduler(jd);
            if (scheduler != null) {
                ScheduleTask<?> task = scheduler.findById(tor.getTaskId());
                if (task != null) {
                    log.debug("任务[{}]正在重新排程", tor);
                    task.runOnce(tor.toExecutionContext());
                }
            }
        }
    }

    public void subtractJob(JobDescriptor jd) {
        boolean removed = this.getJobManager().subtract(jd);
        if (removed) {
            log.debug("该Job已经全部被移除：{}", jd);
            // job移除后需要移除对应的定时任务
            ServerScheduler scheduler = this.findScheduler(jd);
            if (scheduler != null) {
                // 查找对应的任务全部取消
                List<TaskDescriptor> tds = this.getTaskManager().findByJobId(jd.getId());
                if (CollectionUtils.isNotEmpty(tds)) {
                    for (TaskDescriptor td : tds) {
                        String taskId = td.getId();
                        log.debug("Job[{}]相关的任务[{}]正在取消排程", jd, taskId);
                        scheduler.remove(taskId);
                        this.getTaskRecordStore().add(this.buildTaskRecord(taskId, RecordType.TASK_INACTIVE, null));
                        this.getTaskManager().inactive(taskId);
                        log.debug("Job[{}]相关的任务[{}]已经标记为不可用，并已取消排程", jd, taskId);
                    }
                }
            }
        }
    }

    private TaskRecord buildTaskRecord(String taskId, RecordType type, String result) {
        TaskDescriptor task = this.findTaskById(taskId);
        TaskRecord tr = new TaskRecord();
        tr.setType(type.getCode());
        tr.setTask(task);
        tr.setCreatedTime(LocalDateTime.now());
        tr.setResult(result);
        return tr;
    }

    public ServerScheduler findScheduler(JobDescriptor taskDescr) {
        String groupName = this.extractGroupName(taskDescr);
        return this.schedulerManager.getScheduler(groupName);
    }

    private String extractGroupName(JobDescriptor jobDescriptor) {
        JobKeyDescriptor jobKeyDef = jobDescriptor.getKey();
        String jobGroup = jobKeyDef.getGroup();
        if (StringUtils.isBlank(jobGroup)) {
            jobGroup = DEFAULT_JOB_GROUP;
        }
        return jobGroup;
    }

    public List<TaskDescriptor> getAllTasks() {
        return this.getTaskManager().getAllTasks();
    }

    public TaskDescriptor findTaskById(String taskId) {
        return this.getTaskManager().findById(taskId);
    }

    public void triggerById(String taskId, TaskParameters params) {
        TaskDescriptor taskDescriptor = this.findTaskById(taskId);
        if (taskDescriptor == null) {
            throw new RuntimeException(String.format("Task[%s]不存在", taskId));
        }
        this.trigger(new SimpleTaskContext(taskDescriptor), params);
    }

    public void trigger(TaskContext taskContext, TaskParameters params) {
        ServerTaskFunction serverTaskCallable = this.getTaskCallableFactory()
                .createCallable(taskContext);
        serverTaskCallable.apply(new SimpleExecutionContext(taskContext, params, ZonedDateTime.now()));
    }

    public boolean pauseById(String id) {
        TaskDescriptor td = this.findTaskById(id);
        if (td == null) {
            throw new RuntimeException(String.format("Task[%s]不存在", id));
        }
        return this.pause(td);
    }

    public boolean resumeById(String id) {
        TaskDescriptor td = this.findTaskById(id);
        if (td == null) {
            throw new RuntimeException(String.format("Task[%s]不存在", id));
        }
        return this.resume(td);
    }

    public boolean removeById(String id) {
        TaskDescriptor td = this.findTaskById(id);
        if (td == null) {
            throw new RuntimeException(String.format("Task[%s]不存在", id));
        }
        ServerScheduler scheduler = this.findScheduler(td.getJob());
        if (scheduler != null) {
            scheduler.remove(id);
        }
        this.getTaskManager().remove(id);
        return true;
    }

    public boolean resume(TaskDescriptor td) {
        String taskId = td.getId();
        if (!td.isPaused()) {
            log.warn("Task{}正常运行，无需恢复", taskId);
            return false;
        }
        ServerScheduler scheduler = this.findScheduler(td.getJob());
        if (scheduler == null) {
            throw new RuntimeException(String.format("Task[%s]的调度器不存在", taskId));
        }
        scheduler.resume(taskId);
        td.setPaused(false);
        this.getTaskManager().sync(td);
        return true;
    }

    public boolean pause(TaskDescriptor td) {
        String taskId = td.getId();
        if (td.isPaused()) {
            log.warn("Task{}已经暂停", taskId);
            return false;
        }
        ServerScheduler scheduler = this.findScheduler(td.getJob());
        if (scheduler == null) {
            throw new RuntimeException(String.format("Task[%s]的调度器不存在", taskId));
        }
        scheduler.pause(taskId);
        td.setPaused(true);
        this.getTaskManager().sync(td);
        return true;
    }

    public void pauseAll() {
        List<TaskDescriptor> allTasks = this.getAllTasks();
        if (CollectionUtils.isNotEmpty(allTasks)) {
            for (TaskDescriptor td : allTasks) {
                this.pause(td);
            }
        }
    }

    public void resumeAll() {
        List<TaskDescriptor> allTasks = this.getAllTasks();
        for (TaskDescriptor td : allTasks) {
            this.resume(td);
        }
    }

    public void modifyTask(TaskDescriptor td, TriggerDescriptor tgd, Map<String, Object> param) {
        ServerScheduler scheduler = this.findScheduler(td.getJob());
        String taskId = td.getId();
        if (scheduler == null) {
            log.warn("Task{}的调度器不存在", taskId);
        } else {
            scheduler.modify(td, tgd, param);
        }
        if (tgd != null) {
            td.setTrigger(tgd);
        }
        if (param != null) {
            td.setParam(JacksonUtils.toJson(param));
        }
        this.getTaskManager().sync(td);
    }

}
