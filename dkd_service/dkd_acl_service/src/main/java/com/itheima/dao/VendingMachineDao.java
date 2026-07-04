package com.itheima.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.entity.VendingMachineEntity;
import org.apache.ibatis.annotations.*;


@Mapper
public interface VendingMachineDao extends BaseMapper<VendingMachineEntity> {

    /**
     * 根据售货机编号查询售货机
     * @param innerCode
     * @return
     */
    @Select("select * from tb_vending_machine where inner_code=#{innerCode} limit 1")
    VendingMachineEntity findByInnerCode(String innerCode);


    /**
     * 根据clientId查询售货机
     * @param clientId
     * @return
     */
    @Select("select * from tb_vending_machine where client_id=#{clientId} limit 1")
    VendingMachineEntity findByClientId(String clientId);

}
