package com.dkd.http.controller;

import com.dkd.config.constant.TaskStatus;
import com.dkd.entity.TaskEntity;
import com.dkd.entity.TaskStatusEntity;
import com.dkd.entity.TaskTypeEntity;
import com.dkd.http.request.CreateTaskReq;
import com.dkd.http.request.TaskSearchRequest;
import com.dkd.http.request.UserWorkReq;
import com.dkd.service.JobService;
import com.dkd.service.TaskService;
import com.dkd.service.TaskStatusService;
import com.dkd.vo.CollectReportVO;
import com.dkd.vo.Pager;
import com.dkd.vo.TaskReportInfoVO;
import com.dkd.vo.TaskVO;
import com.dkd.vo.UserWorkTop10VO;
import com.dkd.vo.UserWorkVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
@Slf4j
public class TaskController {

    private final TaskService taskService;
    private final TaskStatusService taskStatusService;
    private final JobService jobService;

    /**
     * 创建工单
     */
    @PostMapping("/create")
    public Boolean create(@RequestBody CreateTaskReq req) {
        return taskService.createTask(req);
    }
    /**
     * 工单搜索
     */
    @GetMapping("/search")
    public Pager<TaskVO> search(TaskSearchRequest req) {
        return taskService.search(req);
    }
    /**
     * 工单状态列表
     */
    @GetMapping("/allTaskStatus")
    public List<TaskStatusEntity> allTaskStatus() {
        return taskStatusService.list();
    }
    /**
     * 取消工单
     */
    @PostMapping("/cancel/{taskId}")
    public boolean cancel(@PathVariable String taskId) {return taskService.cancel(taskId);}

    /**
     * 获取工单详情
     */
    @GetMapping("/taskInfo/{taskId}")
    public TaskVO taskInfo(@PathVariable String taskId) {
        return taskService.taskInfo(Long.valueOf(taskId));
    }

    /**
     * 获取补货预警值
     */
    @GetMapping("/supplyAlertValue")
    public Integer supplyAlertValue() {
        return jobService.getAlertValue();
    }
    /**
     * 设置自动补货工单阈值
     */
    @PostMapping("/autoSupplyConfig")
    public boolean autoSupplyConfig(@RequestBody Map<String, Integer> config) {
        return jobService.updateAlertValue(config.get("alertValue"));
    }

    /**
     * 工单类型列表
     */
    @GetMapping("/taskType/list")
    public List<TaskTypeEntity> taskTypeList() {
        return taskService.getTaskTypeList();
    }

    /**
     * 获取工单汇总信息（人员统计头部信息）
     */
    @GetMapping("/taskReportInfo/{start}/{end}")
    public List<TaskReportInfoVO> taskReportInfo(@PathVariable String start, @PathVariable String end) {
        return taskService.getTaskReportInfo(start, end);
    }

    /**
     * 获取工单状态统计
     */
    @GetMapping("/collectReport/{start}/{end}")
    public List<CollectReportVO> collectReport(@PathVariable String start, @PathVariable String end) {
        return taskService.getCollectReport(start, end);
    }

    /**
     * 获取人员排名Top10
     */
    @GetMapping("/userWorkTop10/{start}/{end}/{isRepair}/{regionId}")
    public List<UserWorkTop10VO> userWorkTop10(
            @PathVariable String start,
            @PathVariable String end,
            @PathVariable Boolean isRepair,
            @PathVariable Long regionId) {
        return taskService.getUserWorkTop10(start, end, isRepair, regionId);
    }

    /**
     * 获取用户工作量（工单统计）
     */
    @GetMapping("/userWork")
    public UserWorkVO userWork(UserWorkReq req) {
        return taskService.getUserWork(req);
    }

}
