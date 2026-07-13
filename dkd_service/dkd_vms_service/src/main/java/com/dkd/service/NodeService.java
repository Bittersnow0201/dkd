package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.NodeEntity;
import com.dkd.vo.Pager;

public interface NodeService extends IService<NodeEntity> {

    Pager<NodeEntity> search(Long pageIndex, Long pageSize, String name, Long regionId, Integer businessId);
}
