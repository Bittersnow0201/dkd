package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.TaskDetailEntity;

import java.util.List;

public interface TaskDetailService extends IService<TaskDetailEntity> {

    /**
     * 根据工单ID查询补货明细
     * @param taskId
     * @return
     */
    List<TaskDetailEntity> selectByTaskId(Long taskId);
}
