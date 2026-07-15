package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.StatusTypeEntity;
import com.dkd.vo.Pager;

public interface StatusTypeService extends IService<StatusTypeEntity> {

    /**
     * 设备状态列表（分页搜索）
     */
    Pager<StatusTypeEntity> search(long pageIndex, long pageSize, String descr);
}
