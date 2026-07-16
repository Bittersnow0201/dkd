package com.dkd.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dkd.entity.OrderEntity;
import com.dkd.vo.ChartVO;
import com.dkd.vo.PartnerCollectVO;
import com.dkd.vo.ReportSummaryVO;
import com.dkd.vo.SkuTopVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderDao extends BaseMapper<OrderEntity> {

    /**
     * 统计订单总数
     */
    Long countOrders(@Param("partnerId") Long partnerId,
                     @Param("start") String start,
                     @Param("end") String end,
                     @Param("innerCode") String innerCode);

    /**
     * 统计订单总金额（分）
     */
    Long sumOrderAmount(@Param("partnerId") Long partnerId,
                        @Param("start") String start,
                        @Param("end") String end,
                        @Param("innerCode") String innerCode);

    /**
     * 统计分成总金额（分）
     */
    Long sumTotalBill(@Param("partnerId") Long partnerId,
                      @Param("start") String start,
                      @Param("end") String end,
                      @Param("innerCode") String innerCode);

    /**
     * 合作商分成汇总分页查询
     */
    List<PartnerCollectVO> partnerCollect(@Param("partnerName") String partnerName,
                                          @Param("nodeName") String nodeName,
                                          @Param("start") String start,
                                          @Param("end") String end,
                                          @Param("offset") Long offset,
                                          @Param("pageSize") Long pageSize);

    /**
     * 合作商分成汇总总数
     */
    Long partnerCollectCount(@Param("partnerName") String partnerName,
                             @Param("nodeName") String nodeName,
                             @Param("start") String start,
                             @Param("end") String end);

    /**
     * 汇总统计（订单数、收入、分成）一条SQL搞定
     */
    ReportSummaryVO summary(@Param("partnerId") Long partnerId,
                            @Param("start") String start,
                            @Param("end") String end,
                            @Param("innerCode") String innerCode);

    /**
     * 商品销售 TopN
     */
    List<SkuTopVO> skuTop(@Param("topValue") Integer topValue,
                          @Param("start") String start,
                          @Param("end") String end);

    /**
     * 地区销售额汇总
     */
    List<ChartVO> regionCollect(@Param("start") String start,
                                @Param("end") String end);

    /**
     * 按日销售额统计
     */
    List<ChartVO> amountCollectByDay(@Param("start") String start,
                                     @Param("end") String end);

    /**
     * 按月销售额统计
     */
    List<ChartVO> amountCollectByMonth(@Param("start") String start,
                                       @Param("end") String end);
}
