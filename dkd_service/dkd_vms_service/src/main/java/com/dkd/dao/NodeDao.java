package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.NodeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface NodeDao extends BaseMapper<NodeEntity> {

    @Select("SELECT COUNT(*) FROM tb_vending_machine WHERE node_id = #{nodeId}")
    Integer countVmByNodeId(@Param("nodeId") Long nodeId);
}
