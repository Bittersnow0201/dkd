package com.dkd.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 工单视图对象
 * 用于工单列表/搜索接口的返回数据，包含工单基本信息及嵌套的工单类型信息
 */
@Data
public class TaskVO implements Serializable {
    private static final long serialVersionUID = -7588072737906505848L;

    /**
     * 工单Id
     */
    private Long taskId;

    /**
     * 工单编号
     */
    private String taskCode;

    /**
     * 工单状态：1待办 2进行 3取消 4完成
     */
    private Integer taskStatus;

    /**
     * 设备编号
     */
    private String innerCode;

    /**
     * 创建类型：0自动，1手动
     */
    private Integer createType;

    /**
     * 地址
     */
    private String addr;

    /**
     * 工单负责人Id
     */
    private Integer assignorId;

    /**
     * 工单负责人名称
     */
    private String userName;

    /**
     * 工单描述
     */
    private String desc;

    /**
     * 所属区域Id
     */
    private Long regionId;

    /**
     * 创建日期
     */
    private LocalDateTime createTime;

    /**
     * 最后更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 工单类型信息
     */
    private TaskTypeVO taskType;
}
