//update-begin---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理-点位详情功能-----------
package com.dkd.vo;

import lombok.Data;

/**
 * 点位详情-售货机列表项
 */
@Data
public class NodeVmDetailVO {
    /**
     * 售货机编号
     */
    private String innerCode;
    /**
     * 售货机状态 0:未投放;1-运营;3-撤机
     */
    private Integer vmStatus;
    /**
     * 最后一次补货时间
     */
    private String lastSupplyTime;
}
//update-end---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理-点位详情功能-----------
