package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.VendingMachineEntity;
import com.dkd.vo.Pager;

public interface VendingMachineService extends IService<VendingMachineEntity> {

    /**
     * 搜索售货机（设备状态/设备管理列表）
     */
    Pager<VendingMachineEntity> search(long pageIndex, long pageSize, Integer status, String innerCode);
}
