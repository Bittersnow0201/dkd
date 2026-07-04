package com.lkd.client.service.impl;

import cn.elegent.ac.ElegentAC;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lkd.client.config.ClientConfig;
import com.lkd.client.mapper.VendoutOrderMapper;
import com.lkd.client.msg.*;
import com.lkd.client.pojo.VendoutOrder;
import com.lkd.client.service.DataProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@Transactional //所有方法支持事物回滚
public class DataProcessServcieIml implements DataProcessService {


    @Autowired(required = false)
    private VendoutOrderMapper vendoutOrderMapper;

    @Autowired(required = false)
    private ElegentAC elegentAC;

    @Autowired
    private ClientConfig clientConfig;


    @Override
    public void vendoutReq(VendoutContract vendoutContract) {
        if(vendoutContract.getVendoutData()!=null){
            VendoutData vendoutData = vendoutContract.getVendoutData();
            //先查询出货流水表，是否存在当前订单出货流水
            VendoutOrder vendoutOrder = vendoutOrderMapper.selectById(vendoutData.getOrderNo());
            if(vendoutOrder!=null) {
                log.info("订单重复"+vendoutData.getOrderNo());
                return;
            }

            //创建出货流水记录
            vendoutOrder=new VendoutOrder();
            BeanUtils.copyProperties(vendoutData,vendoutOrder);
            vendoutOrder.setOutTime(LocalDateTime.now()); //出货时间
            vendoutOrder.setResultCode(3);  //3:机器出货中
            vendoutOrderMapper.insert(vendoutOrder);
            //todo: 串口编程--- Rxtx串口开发


            boolean isVendout=false; // 是否成功发货
            if(isVendout){
                log.info("出货货道"+vendoutData.getChannelCode());
                //如果出货成功，修改状态为出货成功
                vendoutOrder.setResultCode(4);  //出货完成
                vendoutOrderMapper.updateById(vendoutOrder);//如果出错，则

                vendoutResp(vendoutData.getOrderNo(),true);  //成功结果
            }else {
                log.error("出货失败"+vendoutData.getChannelCode());
                vendoutOrder.setResultCode(2);  //硬件错误
                vendoutOrderMapper.updateById(vendoutOrder);//如果出错，则

                vendoutResp(vendoutData.getOrderNo(),false);  //失败结果
            }
        }
    }

    @Override
    public void vendoutResp(String orderNo,Boolean success) {
        VendoutOrder vendoutOrder= vendoutOrderMapper.selectById(orderNo);

        VendoutResultContract vendoutResultContract=new VendoutResultContract();
        //售货机编号
        vendoutResultContract.setInnerCode(clientConfig.getInnerCode());
        // 封装出货明细信息
        VendoutData vendoutData=new VendoutData();
        BeanUtils.copyProperties( vendoutOrder,vendoutData );
        vendoutResultContract.setVendoutData(vendoutData);
        //是否成功
        vendoutResultContract.setSuccess(success);
        //向服务端发送结果
        elegentAC.publish(clientConfig.getResultTopic(),vendoutResultContract );

        vendoutOrder.setPushCode(1);//完成上报
        vendoutOrderMapper.updateById(vendoutOrder);

        log.info("向服务端发送结果 :{}",vendoutResultContract);
    }

    @Override
    public void vendoutComplete(String orderNo) {
        log.info("-------------vendoutComplete-------------{}",orderNo);
        VendoutOrder vendoutOrder= vendoutOrderMapper.selectById(orderNo);
        vendoutOrder.setPushCode(1);//完成上报
        vendoutOrderMapper.updateById(vendoutOrder);
    }

    @Override
    public void checkVendoutOrder() {
        //查询所有未上报的，完成时间大于2分钟的。
        QueryWrapper<VendoutOrder> wrapper=new QueryWrapper<>();
        wrapper.lambda()
                .eq(  VendoutOrder::getPushCode,0 )
                .le( VendoutOrder::getOutTime , LocalDateTime.now().plusMinutes(-2));

        List<VendoutOrder> list = vendoutOrderMapper.selectList(wrapper);
        //补偿
        list.stream().forEach( c->{
            log.info("补偿订单：{}",c.getOrderNo());
            vendoutResp(c.getOrderNo(),true);
        });
    }


    /**
     * 模拟状态自检
     */
    @Override
    public void checkStatus() {
        log.info("设备自检");
        // 发送自检报文（模拟）
        VmStatusContract vmStatusContract=new VmStatusContract();
        vmStatusContract.setInnerCode(clientConfig.getInnerCode());

        vmStatusContract.setStatusInfo(new ArrayList<>());
        StatusInfo statusInfo_1001=new StatusInfo();
        statusInfo_1001.setStatusCode("1001");  //零件编码(电源网络)
        statusInfo_1001.setStatus(true);
        vmStatusContract.getStatusInfo().add(statusInfo_1001);

        StatusInfo statusInfo_1002=new StatusInfo();
        statusInfo_1002.setStatusCode("1002");  //零件编码（货道）
        statusInfo_1002.setStatus(true);
        vmStatusContract.getStatusInfo().add(statusInfo_1002);

        StatusInfo statusInfo_1003=new StatusInfo();
        statusInfo_1003.setStatusCode("1003");  //零件编码（传送轴）
        statusInfo_1003.setStatus(true);
        vmStatusContract.getStatusInfo().add(statusInfo_1003);

        //发送自检报文
        elegentAC.publish(clientConfig.getStatusTopic() , vmStatusContract );
    }

}
