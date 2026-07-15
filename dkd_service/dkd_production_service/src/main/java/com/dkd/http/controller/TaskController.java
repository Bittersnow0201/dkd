package com.dkd.http.controller;

import com.dkd.entity.TaskStatusEntity;
import com.dkd.entity.TaskTypeEntity;
import com.dkd.http.request.CreateTaskReq;
import com.dkd.http.request.TaskSearchRequest;
import com.dkd.service.JobService;
import com.dkd.service.TaskService;
import com.dkd.service.TaskStatusService;
import com.dkd.vo.Pager;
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
