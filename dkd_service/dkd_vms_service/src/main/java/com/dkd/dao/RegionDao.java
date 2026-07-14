package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.RegionEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 区域管理数据访问层
 */
@Mapper
public interface RegionDao extends BaseMapper<RegionEntity> {
}
