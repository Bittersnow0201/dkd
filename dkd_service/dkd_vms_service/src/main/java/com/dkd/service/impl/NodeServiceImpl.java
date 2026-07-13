package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.NodeDao;
import com.dkd.entity.NodeEntity;
import com.dkd.service.NodeService;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import org.springframework.stereotype.Service;

@Service
public class NodeServiceImpl extends ServiceImpl<NodeDao, NodeEntity> implements NodeService {

    @Override
    public Pager<NodeEntity> search(Long pageIndex, Long pageSize, String name, Long regionId, Integer businessId) {
        Page<NodeEntity> page = new Page<>(pageIndex, pageSize);
        this.page(page, Wrappers.<NodeEntity>lambdaQuery()
                .like(!Strings.isNullOrEmpty(name), NodeEntity::getName, name)
                .eq(regionId != null, NodeEntity::getRegionId, regionId)
                .eq(businessId != null, NodeEntity::getBusinessId, businessId)
                .orderByDesc(NodeEntity::getId));
        page.getRecords().forEach(node -> {
            Integer vmCount = this.baseMapper.countVmByNodeId(node.getId());
            node.setVmCount(vmCount == null ? 0 : vmCount);
        });
        return Pager.build(page);
    }
}
