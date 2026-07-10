package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.BusinessEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface BusinessDao extends BaseMapper<BusinessEntity> {

    @Select("SELECT COUNT(*) FROM tb_node WHERE business_id = #{businessId}")
    Integer countNodesByBusinessId(@Param("businessId") Integer businessId);
}