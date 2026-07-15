package com.dkd.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 售货机列表项（运营端设备管理）
 */
@Data
public class VmListVO {

    /** 售货机Id */
    private String id;

    /** 售货机类型Id */
    private Integer vmType;

    /** 机器编号 */
    private String innerCode;

    /** 点位Id */
    private String nodeId;

    /** 售货机状态，0:未投放;1-运营;3-撤机 */
    private Integer vmStatus;

    /** 上次补货时间 */
    private LocalDateTime lastSupplyTime;

    /** 所属商圈Id */
    private Integer businessId;

    /** 所属区域Id */
    private String regionId;

    /** 是否故障 */
    private Boolean fault = false;

    /** 所属点位信息 */
    private NodeInfo node = new NodeInfo();

    /** 所属区域信息 */
    private RegionInfo region = new RegionInfo();

    /** 售货机类型 */
    private TypeInfo type = new TypeInfo();

    /** 合作商名称 */
    private String ownerName;

    /** 设备运行状态明细 */
    private Map<String, Boolean> status = defaultStatus();

    private static Map<String, Boolean> defaultStatus() {
        Map<String, Boolean> map = new HashMap<>();
        map.put("10001", false);
        map.put("10002", false);
        map.put("10003", false);
        return map;
    }

    @Data
    public static class NodeInfo {
        private String id = "";
        private String name = "";
        private String addr = "";
    }

    @Data
    public static class RegionInfo {
        private String id = "";
        private String name = "";
        private Integer nodeCount = 0;
    }

    @Data
    public static class TypeInfo {
        private String name = "";
        private Integer channelMaxCapacity = 0;
    }
}
