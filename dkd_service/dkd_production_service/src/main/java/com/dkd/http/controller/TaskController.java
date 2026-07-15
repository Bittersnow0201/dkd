package com.dkd.http.controller;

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
import com.dkd.vo.RankVO;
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
     * 完成工单
     */
    @GetMapping("/complete/{taskId}")
    public boolean complete(@PathVariable String taskId) {
        if (taskId == null || taskId.trim().isEmpty()) {
            return false;
        }
        return taskService.complete(taskId);
    }

    /**
     * 接受工单
     */
    @GetMapping("/accept/{taskId}")
    public boolean accept(@PathVariable String taskId) {
        if (taskId == null || taskId.trim().isEmpty()) {
            return false;
        }
        return taskService.accept(taskId);
    }

    /**
     * 创建工单
     */
    @PostMapping("/create")
    public Boolean create(@RequestBody CreateTaskReq req) {
        if (req == null) {
            return false;
        }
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
     * 拒绝/取消工单
     */
    @PostMapping("/cancel/{taskId}")
    public boolean cancel(@PathVariable String taskId) {
        if (taskId == null || taskId.trim().isEmpty()) {
            return false;
        }
        return taskService.cancel(taskId);
    }

    /**
     * 获取工单详情
     */
    @GetMapping("/taskInfo/{taskId}")
    public TaskVO taskInfo(@PathVariable String taskId) {
        if (taskId == null || taskId.trim().isEmpty()) {
            return null;
        }
        try {
            return taskService.taskInfo(Long.valueOf(taskId));
        } catch (NumberFormatException e) {
            log.warn("taskInfo: 无效的taskId: {}", taskId);
            return null;
        }
    }

    /**
     * 获取补货预警值
     */
    @GetMapping("/supplyAlertValue")
    public Integer supplyAlertValue() {
        Integer value = jobService.getAlertValue();
        return value != null ? value : 0;
    }

    /**
     * 设置自动补货工单阈值
     */
    @PostMapping("/autoSupplyConfig")
    public boolean autoSupplyConfig(@RequestBody Map<String, Integer> config) {
        if (config == null || !config.containsKey("alertValue") || config.get("alertValue") == null) {
            log.warn("autoSupplyConfig: 请求参数为空");
            return false;
        }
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
     * 获取用户排名情况
     */
    @GetMapping("/rank/{userId}")
    public RankVO rank(@PathVariable Integer userId) {
        return taskService.rank(userId);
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

    //update-begin---author:admin ---date:20260715  for：【帝可得】设备详情-补货/维修次数-----------
    /** 设备补货次数 */
    @GetMapping("/supplyCount/{innerCode}/{start}/{end}")
    public Integer supplyCount(@PathVariable String innerCode,
                               @PathVariable String start,
                               @PathVariable String end) {
        return taskService.supplyCount(innerCode, start, end);
    }

    /** 设备维修次数 */
    @GetMapping("/repairCount/{innerCode}/{start}/{end}")
    public Integer repairCount(@PathVariable String innerCode,
                               @PathVariable String start,
                               @PathVariable String end) {
        return taskService.repairCount(innerCode, start, end);
    }
    //update-end---author:admin ---date:20260715  for：【帝可得】设备详情-补货/维修次数-----------
}