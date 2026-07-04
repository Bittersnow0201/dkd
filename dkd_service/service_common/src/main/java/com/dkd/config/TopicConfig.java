package com.dkd.config;

/**
 * 消息队列中的主题配置
 */
public class TopicConfig {

    /**
     * 完成运维工单主题
     */
    public final static String VMS_COMPLETED_TOPIC = "server/vms/completed";


    /**
     * 补货工单主题
     */
    public final static String VMS_SUPPLY_TOPIC = "server/vms/supply";

    /**
     * 检查是否需要补货的主题
     */
    public final static String VMS_AUTO_SUPPLY_TOPIC = "server/vms/autosupply";


    /**
     * 通知工单服务创建自动补货工单主题
     */
    public final static String TASK_SUPPLY_TOPIC = "server/task/supply";


    /**
     * 状态上报主题
     */
    public final static String VMS_STATUS_TOPIC = "server/vms/status";


    /**
     * 通知出货主题
     */
    public final static String VMS_VENDOUT_TOPIC = "server/vms/vendout";

    /**
     * 出货结果主题（终端->服务端）
     */
    public final static String VMS_RESULT_TOPIC = "server/vms/result";

    /**
     * 发送到售货机终端 出货协议
     * @param innerCode
     * @return
     */
    public static String getVendoutTopic(String innerCode){
        return "vm/"+innerCode+"/vendout";
    }



    /**
     * 设备端抛异常处理主题
     */
    public final static String MACHINE_VENDOUT_ERR = "server/vm/vendout/error";

    /**
     * 订单超时检测主题
     */
    public final static String ORDER_CHECK_TOPIC = "server/order/check";
}
