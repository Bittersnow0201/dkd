package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.NodeEntity;
import com.dkd.vo.NodeVmDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NodeDao extends BaseMapper<NodeEntity> {

    @Select("SELECT COUNT(*) FROM tb_vending_machine WHERE node_id = #{nodeId}")
    Integer countVmByNodeId(@Param("nodeId") Long nodeId);

    //update-begin---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理-点位详情功能-----------
    @Select("SELECT inner_code AS innerCode, vm_status AS vmStatus, last_supply_time AS lastSupplyTime FROM tb_vending_machine WHERE node_id = #{nodeId}")
    List<NodeVmDetailVO> selectVmListByNodeId(@Param("nodeId") Long nodeId);
    //update-end---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理-点位详情功能-----------
}
