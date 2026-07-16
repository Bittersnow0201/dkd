package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.NodeEntity;
import com.dkd.vo.NodeCollectVO;
import com.dkd.vo.NodeVmDetailVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NodeDao extends BaseMapper<NodeEntity> {

    @Insert("INSERT INTO tb_node(name, addr, business_id, region_id, create_user_id, owner_id, owner_name, area_code) " +
            "VALUES(#{name}, #{addr}, #{businessId}, #{regionId}, #{createUserId}, #{ownerId}, #{ownerName}, #{areaCode})")
    int insertNode(NodeEntity node);
    @Select("SELECT COUNT(*) FROM tb_vending_machine WHERE node_id = #{nodeId}")
    Integer countVmByNodeId(@Param("nodeId") Long nodeId);

    //update-begin---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理-点位详情功能-----------
    @Select("SELECT inner_code AS innerCode, vm_status AS vmStatus, last_supply_time AS lastSupplyTime FROM tb_vending_machine WHERE node_id = #{nodeId}")
    List<NodeVmDetailVO> selectVmListByNodeId(@Param("nodeId") Long nodeId);
    //update-end---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理-点位详情功能-----------

    /**
     * 合作商点位汇总统计
     */
    @Select("SELECT p.name AS name, COUNT(n.id) AS value FROM tb_node n LEFT JOIN lkd_user.tb_partner p ON n.owner_id = p.id GROUP BY n.owner_id, p.name ORDER BY value DESC")
    List<NodeCollectVO> nodeCollect();

    /**
     * 点位总数
     */
    @Select("SELECT COUNT(*) FROM tb_node")
    Long countNodes();
}
