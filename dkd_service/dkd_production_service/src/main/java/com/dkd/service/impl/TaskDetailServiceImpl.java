package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.TaskDetailDao;
import com.dkd.entity.TaskDetailEntity;
import com.dkd.service.TaskDetailService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskDetailServiceImpl extends ServiceImpl<TaskDetailDao, TaskDetailEntity> implements TaskDetailService {

    @Override
    public List<TaskDetailEntity> selectByTaskId(Long taskId) {
        LambdaQueryWrapper<TaskDetailEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(TaskDetailEntity::getTaskId, taskId);
        return list(wrapper);
    }
}
