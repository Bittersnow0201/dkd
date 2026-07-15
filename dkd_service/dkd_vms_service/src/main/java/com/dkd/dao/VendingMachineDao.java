package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.VendingMachineEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface VendingMachineDao extends BaseMapper<VendingMachineEntity> {
}
