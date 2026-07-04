
/**
出货信息表
 */
DROP TABLE IF EXISTS tb_vendout_order;
CREATE TABLE tb_vendout_order
(
	order_no VARCHAR(50) NOT NULL COMMENT '订单号',
	channel_code VARCHAR(10)  NULL DEFAULT '' COMMENT '货道编码',
	sku_id BIGINT(30)  COMMENT '商品id',
   	out_time TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP COMMENT '售货机出货时间',
	result_code INT(11) NULL DEFAULT 0 COMMENT '出货结果编号: 1-货道售空,2-设备故障,3-机器出货中,4-机器完成出货,5-服务器超时',
    push_code INT(11) NULL DEFAULT 0 COMMENT '上报结果编号: 1-上报成功, 0:未上报 ',
	PRIMARY KEY (order_no)
);