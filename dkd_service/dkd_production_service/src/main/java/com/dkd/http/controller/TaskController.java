package com.dkd.http.controller;

import com.dkd.config.constant.TaskStatus;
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

    @PostMapping("/create")
    public Boolean create(@RequestBody CreateTaskReq req) {
        return taskService.createTask(req);
    }

    @GetMapping("/search")
    public Pager<TaskVO> search(TaskSearchRequest req) {
        return taskService.search(req);
    }

    @GetMapping("/allTaskStatus")
    public List<TaskStatusEntity> allTaskStatus() {
        return taskStatusService.list();
    }



}
