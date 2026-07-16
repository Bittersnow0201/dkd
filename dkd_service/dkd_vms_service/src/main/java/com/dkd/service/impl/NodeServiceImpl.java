package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.BusinessDao;
import com.dkd.dao.NodeDao;
import com.dkd.dao.RegionDao;
import com.dkd.entity.BusinessEntity;
import com.dkd.entity.NodeEntity;
import com.dkd.entity.RegionEntity;
import com.dkd.service.NodeService;
import com.dkd.vo.BusinessVO;
import com.dkd.vo.NodeCollectVO;
import com.dkd.vo.NodeVO;
import com.dkd.vo.NodeVmDetailVO;
import com.dkd.vo.Pager;
import com.dkd.vo.RegionVO;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NodeServiceImpl extends ServiceImpl<NodeDao, NodeEntity> implements NodeService {

    private final RegionDao regionDao;
    private final BusinessDao businessDao;

    @Override
    public Pager<NodeVO> search(Long pageIndex, Long pageSize, String name, Long regionId, Integer businessId) {
        Page<NodeEntity> page = new Page<>(pageIndex, pageSize);
        this.page(page, Wrappers.<NodeEntity>lambdaQuery()
                .like(!Strings.isNullOrEmpty(name), NodeEntity::getName, name)
                .eq(regionId != null, NodeEntity::getRegionId, regionId)
                .eq(businessId != null, NodeEntity::getBusinessId, businessId)
                .orderByDesc(NodeEntity::getId));

        List<NodeEntity> nodeList = page.getRecords();
        if (nodeList.isEmpty()) {
            Pager<NodeVO> emptyPager = new Pager<>();
            emptyPager.setPageIndex(pageIndex);
            emptyPager.setPageSize(pageSize);
            emptyPager.setTotalCount(0);
            emptyPager.setCurrentPageRecords(Collections.emptyList());
            return emptyPager;
        }

        // 收集所有 regionId 和 businessId，批量查询
        Set<Long> regionIds = nodeList.stream()
                .map(NodeEntity::getRegionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Integer> businessIds = nodeList.stream()
                .map(NodeEntity::getBusinessId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 批量查询区域和商圈
        Map<Long, RegionVO> regionMap = Collections.emptyMap();
        if (!regionIds.isEmpty()) {
            List<RegionEntity> regionEntities = regionDao.selectBatchIds(regionIds);
            regionMap = regionEntities.stream()
                    .collect(Collectors.toMap(RegionEntity::getId, r -> {
                        RegionVO vo = new RegionVO();
                        BeanUtils.copyProperties(r, vo);
                        return vo;
                    }));
        }

        Map<Integer, BusinessVO> businessMap = Collections.emptyMap();
        if (!businessIds.isEmpty()) {
            List<BusinessEntity> businessEntities = businessDao.selectBatchIds(businessIds);
            businessMap = businessEntities.stream()
                    .collect(Collectors.toMap(BusinessEntity::getId, b -> {
                        BusinessVO vo = new BusinessVO();
                        BeanUtils.copyProperties(b, vo);
                        return vo;
                    }));
        }

        // 转换为 NodeVO
        final Map<Long, RegionVO> finalRegionMap = regionMap;
        final Map<Integer, BusinessVO> finalBusinessMap = businessMap;
        List<NodeVO> voList = nodeList.stream().map(node -> {
            NodeVO vo = new NodeVO();
            BeanUtils.copyProperties(node, vo);
            // 查询售货机数量
            Integer vmCount = this.baseMapper.countVmByNodeId(node.getId());
            vo.setVmCount(vmCount == null ? 0 : vmCount);
            // 设置嵌套对象
            if (node.getRegionId() != null) {
                vo.setRegion(finalRegionMap.get(node.getRegionId()));
            }
            if (node.getBusinessId() != null) {
                vo.setBusinessType(finalBusinessMap.get(node.getBusinessId()));
            }
            return vo;
        }).collect(Collectors.toList());

        Pager<NodeVO> pager = new Pager<>();
        pager.setPageIndex(page.getCurrent());
        pager.setPageSize(page.getSize());
        pager.setTotalCount(page.getTotal());
        pager.setCurrentPageRecords(voList);
        return pager;
    }

    //update-begin---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理功能-----------
    @Override
    public Boolean addNode(NodeEntity node) {
        return this.baseMapper.insert(node) > 0;
    }

    @Override
    public Boolean updateNode(Long id, NodeEntity node) {
        LambdaUpdateWrapper<NodeEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(NodeEntity::getId, id);
        if (!Strings.isNullOrEmpty(node.getName())) {
            wrapper.set(NodeEntity::getName, node.getName());
        }
        if (!Strings.isNullOrEmpty(node.getAddr())) {
            wrapper.set(NodeEntity::getAddr, node.getAddr());
        }
        if (node.getAreaCode() != null) {
            wrapper.set(NodeEntity::getAreaCode, node.getAreaCode());
        }
        if (node.getRegionId() != null) {
            wrapper.set(NodeEntity::getRegionId, node.getRegionId());
        }
        if (node.getBusinessId() != null) {
            wrapper.set(NodeEntity::getBusinessId, node.getBusinessId());
        }
        if (node.getOwnerId() != null) {
            wrapper.set(NodeEntity::getOwnerId, node.getOwnerId());
        }
        if (!Strings.isNullOrEmpty(node.getOwnerName())) {
            wrapper.set(NodeEntity::getOwnerName, node.getOwnerName());
        }
        return this.update(wrapper);
    }

    @Override
    public Boolean deleteNode(Long id) {
        return this.removeById(id);
    }

    @Override
    public List<NodeVmDetailVO> getVmList(Long nodeId) {
        return this.baseMapper.selectVmListByNodeId(nodeId);
    }
    //update-end---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理功能-----------

    @Override
    public List<NodeCollectVO> nodeCollect() {
        return this.baseMapper.nodeCollect();
    }
}
