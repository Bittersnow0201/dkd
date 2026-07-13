package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.TaskDetailEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskDetailDao extends BaseMapper<TaskDetailEntity> {
}
