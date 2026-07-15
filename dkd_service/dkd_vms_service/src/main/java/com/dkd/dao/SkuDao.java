package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.SkuEntity;
import com.dkd.vo.BusinessTopSkuVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SkuDao extends BaseMapper<SkuEntity> {

    /**
     * 按商圈统计订单销量前10（跨库查询 lkd_order）
     */
    @Select("SELECT CAST(o.sku_id AS CHAR) AS skuId, " +
            "ANY_VALUE(o.sku_name) AS skuName, " +
            "ANY_VALUE(s.sku_image) AS image " +
            "FROM lkd_order.tb_order o " +
            "LEFT JOIN tb_sku s ON o.sku_id = s.sku_id " +
            "WHERE o.business_id = #{businessId} AND o.sku_id IS NOT NULL AND o.sku_id > 0 " +
            "GROUP BY o.sku_id " +
            "ORDER BY COUNT(*) DESC " +
            "LIMIT 10")
    List<BusinessTopSkuVO> selectBusinessTop10(@Param("businessId") Integer businessId);

    @Select("SELECT COUNT(*) FROM tb_channel WHERE sku_id = #{skuId}")
    Integer countChannelBySkuId(@Param("skuId") Long skuId);
}
