package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.SkuClassEntity;
import com.dkd.vo.Pager;

public interface SkuClassService extends IService<SkuClassEntity> {

    Pager<SkuClassEntity> findPage(long pageIndex, long pageSize, String className);
}
