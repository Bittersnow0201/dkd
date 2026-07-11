package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工单类型视图对象
 * 嵌套在 TaskVO 中返回，包含类型名称、类型ID及所属大类（运维/运营）
 */
@Data
public class TaskTypeVO implements Serializable {
    private static final long serialVersionUID = -2402097341743007408L;

    /**
     * 类型名称：投放工单、补货工单、维修工单、撤机工单
     */
    private String typeName;

    /**
     * 1：投放工单 2：补货工单 3：维修工单 4：撤机工单
     */
    private Integer typeId;

    /**
     * 1：运维工单；2：运营工单
     */
    private Integer type;
}
