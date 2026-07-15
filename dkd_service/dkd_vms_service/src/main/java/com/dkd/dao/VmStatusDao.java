package com.dkd.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 设备状态查询 DAO
 */
@Mapper
public interface VmStatusDao {

    /**
     * 查询10个故障设备
     */
    @Select("SELECT vm.inner_code AS innerCode, " +
            "COALESCE(n.addr, '') AS address, " +
            "COALESCE(DATE_FORMAT(vm.last_supply_time, '%Y-%m-%d %H:%i:%s'), '') AS time " +
            "FROM tb_vending_machine vm " +
            "LEFT JOIN tb_node n ON vm.node_id = n.id " +
            "WHERE vm.vm_status = 2 " +
            "ORDER BY vm.last_supply_time DESC " +
            "LIMIT 10")
    List<Map<String, Object>> top10Fault();

    /**
     * 故障设备总数
     */
    @Select("SELECT COUNT(*) FROM tb_vending_machine WHERE vm_status = 2")
    Long countFault();

    /**
     * 故障设备分页查询
     */
    @Select("SELECT vm.inner_code AS innerCode, " +
            "COALESCE(n.addr, '') AS address " +
            "FROM tb_vending_machine vm " +
            "LEFT JOIN tb_node n ON vm.node_id = n.id " +
            "WHERE vm.vm_status = 2 " +
            "ORDER BY vm.last_supply_time DESC " +
            "LIMIT #{offset}, #{pageSize}")
    List<Map<String, Object>> troublePage(@Param("offset") Long offset,
                                           @Param("pageSize") Long pageSize);

    /**
     * 查询所有运营中的售货机（用于自动补货检查）
     */
    @Select("SELECT vm.inner_code AS innerCode, " +
            "vm.last_supply_time AS lastSupplyTime, " +
            "COALESCE(n.addr, '') AS addr, " +
            "n.owner_id AS ownerId, " +
            "n.region_id AS regionId " +
            "FROM tb_vending_machine vm " +
            "LEFT JOIN tb_node n ON vm.node_id = n.id " +
            "WHERE vm.vm_status = 1 " +
            "ORDER BY vm.last_supply_time ASC")
    List<Map<String, Object>> findOperatingVms();
}
