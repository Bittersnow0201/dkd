package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.OrderCollectEntity;
import com.dkd.http.request.OrderSearchReq;
import com.dkd.vo.OrderVO;
import com.dkd.vo.Pager;
import org.springframework.stereotype.Service;


public interface ReportOrderService extends IService<OrderCollectEntity> {
    Pager<OrderVO> amountInfot(OrderSearchReq req);
}
