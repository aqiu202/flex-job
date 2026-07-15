package com.github.aqiu202.sched.server.controller;

import com.github.aqiu202.sched.server.task.TaskManager;
import com.github.aqiu202.sched.core.job.JobDescriptor;
import com.github.aqiu202.sched.core.task.TaskDescriptor;
import com.github.aqiu202.flex.util.CollectionUtils;
import com.github.aqiu202.sched.server.data.JsonResult;
import com.github.aqiu202.sched.server.job.JobStore;
import com.github.aqiu202.sched.server.manage.ServerTaskManager;
import com.github.aqiu202.sched.server.schedule.ServerScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;

@Singleton
@Path("apis")
public class JobController {

    private static final Logger log = LoggerFactory.getLogger(JobController.class);

    @Inject
    private JobStore jobStore;
    @Inject
    private TaskManager taskManager;
    @Resource
    private ServerTaskManager serverTaskManager;

    @GET
    @Path("jobs")
    public JsonResult jobs(@QueryParam("offset") @DefaultValue("0") int offset,
                           @QueryParam("limit") @DefaultValue("10") int limit, Map<String, SortedSet<String>> params) {
        return JsonResult.judge(
                this.jobStore.paging(offset / limit + 1, limit, null));
    }

    @GET
    @Path("searchJobs")
    public JsonResult searchJobs(@QueryParam("limit") @DefaultValue("10") int limit, Map<String, String> params) {
        return JsonResult.judge(
                this.jobStore.search(limit, params));
    }

    @POST
    @Path("jobs/remove/{id}")
    public JsonResult removeJob(@PathParam("id") String id) {
        JobDescriptor jd = this.jobStore.findById(id);
        if (jd == null) {
            throw new IllegalArgumentException("该Job不存在");
        }
        this.jobStore.remove(jd);
        ServerScheduler scheduler = this.serverTaskManager.findScheduler(jd);
        // 查找对应的任务全部取消
        List<TaskDescriptor> tds = this.taskManager.findByJobId(jd.getId());
        if (CollectionUtils.isNotEmpty(tds)) {
            for (TaskDescriptor td : tds) {
                String taskId = td.getId();
                log.debug("Job[{}]相关的任务[{}]正在取消排程", jd, taskId);
                if (scheduler != null) {
                    scheduler.remove(taskId);
                }
                this.taskManager.remove(taskId);
                log.debug("Job[{}]相关的任务[{}]取消排程并删除", jd, taskId);
            }
        }
        return JsonResult.ok();
    }

    public void test() {

    }

}
