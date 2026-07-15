package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.VmTypeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface VmTypeDao extends BaseMapper<VmTypeEntity> {

    @Select("select count(1) from tb_vending_machine where vm_type = #{typeId}")
    int countVmByTypeId(Integer typeId);
}
