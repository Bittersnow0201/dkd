package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.SkuEntity;
import com.dkd.vo.Pager;

public interface SkuService extends IService<SkuEntity> {

    Pager<SkuEntity> findPage(long pageIndex, long pageSize, Integer classId, String skuName);

    boolean update(SkuEntity skuEntity);
}
