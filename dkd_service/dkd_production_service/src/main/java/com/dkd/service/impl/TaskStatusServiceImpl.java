package com.dkd.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.TaskStatus;
import com.dkd.dao.TaskStatusDao;
import com.dkd.entity.TaskStatusEntity;
import com.dkd.service.TaskStatusService;
import org.springframework.stereotype.Service;

@Service
public class TaskStatusServiceImpl extends ServiceImpl<TaskStatusDao, TaskStatusEntity> implements TaskStatusService  {
}
