package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.VmTypeEntity;
import com.dkd.vo.Pager;

public interface VmTypeService extends IService<VmTypeEntity> {

    Pager<VmTypeEntity> search(long pageIndex, long pageSize, String name);

    VmTypeEntity getDetail(Integer typeId);
}
