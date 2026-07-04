package com.lkd.client.handler;

import cn.elegent.ac.ACHandler;
import cn.elegent.ac.annotation.Topic;
import com.lkd.client.msg.VendoutContract;
import com.lkd.client.service.DataProcessService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 接收出货指令
 */
@Component
@Topic(value = "vm/${vm.innerCode}/vendout")
@Slf4j
public class VendOutHandler implements ACHandler<VendoutContract> {

    @Autowired
    private DataProcessService dataProcessService;

    @Override
    public void process(String topic, VendoutContract vendoutContract) throws Exception {
        log.info("-----发货处理-----{}",vendoutContract);
        dataProcessService.vendoutReq(vendoutContract);
    }
}