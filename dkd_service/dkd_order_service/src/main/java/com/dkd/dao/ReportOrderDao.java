package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.OrderCollectEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReportOrderDao extends BaseMapper<OrderCollectEntity> {
}
