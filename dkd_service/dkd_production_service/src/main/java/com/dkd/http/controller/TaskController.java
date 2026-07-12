package com.dkd.http.controller;

import com.dkd.config.constant.TaskStatus;
import com.dkd.entity.TaskEntity;
import com.dkd.entity.TaskStatusEntity;
import com.dkd.http.request.CreateTaskReq;
import com.dkd.http.request.TaskSearchRequest;
import com.dkd.service.TaskService;
import com.dkd.service.TaskStatusService;
import com.dkd.vo.Pager;
import com.dkd.vo.TaskVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
@Slf4j
public class TaskController {

    private final TaskService taskService;
    private final TaskStatusService taskStatusService;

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
    public TaskEntity taskInfo(@PathVariable String taskId) {
        //TODO 创建详情service 查询
        return taskService.taskInfo(taskId);
    }
    /**
     * 获取补货预警值
     */
    @GetMapping("/supplyAlertValue")
    public Integer supplyAlertValue() {
        //TODO 创建预警service 查询
        return null;
    }
    /**
     * 设置自动补货工单阈值
     */
    @PostMapping("/autoSupplyConfig")
    public boolean autoSupplyConfig() {
        //TODO 创建预警service 修改预警值
        return true;
    }




}
