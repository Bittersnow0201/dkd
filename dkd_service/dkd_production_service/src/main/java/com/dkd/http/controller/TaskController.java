package com.dkd.http.controller;

import com.dkd.config.constant.TaskStatus;
import com.dkd.entity.TaskEntity;
import com.dkd.entity.TaskStatusEntity;
import com.dkd.entity.TaskTypeEntity;
import com.dkd.http.request.CreateTaskReq;
import com.dkd.http.request.TaskSearchRequest;
import com.dkd.service.JobService;
import com.dkd.service.TaskService;
import com.dkd.service.TaskStatusService;
import com.dkd.vo.Pager;
import com.dkd.vo.RankVO;
import com.dkd.vo.TaskVO;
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
     * 获取用户排名情况
     */
    @GetMapping("/rank/{userId}")
    public RankVO rank(@PathVariable Integer userId) {
        return taskService.rank(userId);
    }




}
