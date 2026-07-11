package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.TaskTypeEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TaskTypeDao extends BaseMapper<TaskTypeEntity> {
}
