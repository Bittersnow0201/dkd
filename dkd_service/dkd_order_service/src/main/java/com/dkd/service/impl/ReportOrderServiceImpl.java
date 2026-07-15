package com.dkd.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.ReportOrderDao;
import com.dkd.entity.OrderCollectEntity;
import com.dkd.http.request.OrderSearchReq;
import com.dkd.service.ReportOrderService;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ReportOrderServiceImpl extends ServiceImpl<ReportOrderDao,
        OrderCollectEntity> implements ReportOrderService {
    @Override
    public Pager<OrderVO> amountInfot(OrderSearchReq req) {

        //TODO 待完善
        return null;
    }
}
