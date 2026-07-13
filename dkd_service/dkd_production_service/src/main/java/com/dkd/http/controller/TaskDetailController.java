package com.dkd.http.controller;

import com.dkd.entity.TaskDetailEntity;
import com.dkd.service.TaskDetailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
public class TaskDetailController {

    private final TaskDetailService taskDetailService;

    /**
     * 获取工单补货明细
     */
    @GetMapping("/taskDetails/{taskId}")
    public List<TaskDetailEntity> taskDetails(@PathVariable String taskId) {
        return taskDetailService.selectByTaskId(Long.valueOf(taskId));
    }
}
