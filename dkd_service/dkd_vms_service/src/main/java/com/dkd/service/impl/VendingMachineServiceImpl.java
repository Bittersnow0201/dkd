package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.VmStatus;
import com.dkd.dao.NodeDao;
import com.dkd.dao.RegionDao;
import com.dkd.dao.VendingMachineDao;
import com.dkd.dao.VmTypeDao;
import com.dkd.entity.ChannelEntity;
import com.dkd.entity.NodeEntity;
import com.dkd.entity.RegionEntity;
import com.dkd.entity.VendingMachineEntity;
import com.dkd.entity.VmTypeEntity;
import com.dkd.exception.LogicException;
import com.dkd.http.request.CreateVmReq;
import com.dkd.service.ChannelService;
import com.dkd.service.VendingMachineService;
import com.dkd.utils.UUIDUtils;
import com.dkd.vo.Pager;
import com.dkd.vo.VmListVO;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendingMachineServiceImpl
        extends ServiceImpl<VendingMachineDao, VendingMachineEntity>
        implements VendingMachineService {

    private final NodeDao nodeDao;
    private final RegionDao regionDao;
    private final VmTypeDao vmTypeDao;
    private final ChannelService channelService;

    @Override
    public Pager<VmListVO> search(long pageIndex, long pageSize, Integer status, String innerCode) {
        Page<VendingMachineEntity> page = new Page<>(pageIndex, pageSize);
        this.page(page, Wrappers.<VendingMachineEntity>lambdaQuery()
                .eq(status != null, VendingMachineEntity::getVmStatus, status)
                .like(!Strings.isNullOrEmpty(innerCode), VendingMachineEntity::getInnerCode, innerCode)
                .orderByDesc(VendingMachineEntity::getId));

        List<VendingMachineEntity> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            Pager<VmListVO> empty = new Pager<>();
            empty.setPageIndex(page.getCurrent());
            empty.setPageSize(page.getSize());
            empty.setTotalCount(page.getTotal());
            empty.setCurrentPageRecords(Collections.emptyList());
            return empty;
        }

        Set<Long> nodeIds = records.stream()
                .map(VendingMachineEntity::getNodeId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> regionIds = records.stream()
                .map(VendingMachineEntity::getRegionId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Integer> typeIds = records.stream()
                .map(VendingMachineEntity::getVmType)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, NodeEntity> nodeMap = CollectionUtils.isEmpty(nodeIds)
                ? Collections.emptyMap()
                : nodeDao.selectBatchIds(nodeIds).stream()
                .collect(Collectors.toMap(NodeEntity::getId, Function.identity(), (a, b) -> a));
        Map<Long, RegionEntity> regionMap = CollectionUtils.isEmpty(regionIds)
                ? Collections.emptyMap()
                : regionDao.selectBatchIds(regionIds).stream()
                .collect(Collectors.toMap(RegionEntity::getId, Function.identity(), (a, b) -> a));
        Map<Integer, VmTypeEntity> typeMap = CollectionUtils.isEmpty(typeIds)
                ? Collections.emptyMap()
                : vmTypeDao.selectBatchIds(typeIds).stream()
                .collect(Collectors.toMap(VmTypeEntity::getTypeId, Function.identity(), (a, b) -> a));

        List<VmListVO> voList = records.stream()
                .map(vm -> toListVO(vm, nodeMap, regionMap, typeMap))
                .collect(Collectors.toList());

        Pager<VmListVO> pager = new Pager<>();
        pager.setPageIndex(page.getCurrent());
        pager.setPageSize(page.getSize());
        pager.setTotalCount(page.getTotal());
        pager.setCurrentPageRecords(voList);
        return pager;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean create(CreateVmReq req) {
        if (req == null || req.getVmType() == null) {
            throw new LogicException("售货机类型不能为空");
        }
        if (Strings.isNullOrEmpty(req.getNodeId())) {
            throw new LogicException("所属点位不能为空");
        }
        if (req.getCreateUserId() == null) {
            throw new LogicException("创建人不能为空");
        }

        VmTypeEntity vmType = vmTypeDao.selectById(req.getVmType());
        if (vmType == null) {
            throw new LogicException("售货机类型不存在");
        }
        NodeEntity node = nodeDao.selectById(Long.valueOf(req.getNodeId()));
        if (node == null) {
            throw new LogicException("点位不存在");
        }

        String innerCode = UUIDUtils.getUUID();
        VendingMachineEntity vm = new VendingMachineEntity();
        vm.setVmType(req.getVmType());
        vm.setInnerCode(innerCode);
        vm.setNodeId(node.getId());
        vm.setVmStatus(VmStatus.VM_STATUS_NODEPLOY);
        vm.setLastSupplyTime(LocalDateTime.of(2000, 1, 1, 0, 0));
        vm.setCityCode(node.getAreaCode() == null ? "0" : String.valueOf(node.getAreaCode()));
        vm.setAreaId(node.getAreaCode() == null ? 0 : node.getAreaCode());
        vm.setCreateUserId(req.getCreateUserId().longValue());
        vm.setClientId(UUIDUtils.generateClientId(innerCode));
        vm.setBusinessId(node.getBusinessId());
        vm.setRegionId(node.getRegionId());
        vm.setOwnerId(node.getOwnerId());
        vm.setOwnerName(node.getOwnerName());
        boolean saved = this.save(vm);
        if (!saved) {
            return false;
        }

        List<ChannelEntity> channels = buildChannels(vm, vmType);
        if (channels.isEmpty()) {
            throw new LogicException("售货机类型货道行列配置无效");
        }
        return channelService.saveBatch(channels);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateNode(Long id, Long nodeId) {
        if (id == null) {
            throw new LogicException("售货机Id不能为空");
        }
        if (nodeId == null) {
            throw new LogicException("点位Id不能为空");
        }
        VendingMachineEntity vm = this.getById(id);
        if (vm == null) {
            throw new LogicException("售货机不存在");
        }
        NodeEntity node = nodeDao.selectById(nodeId);
        if (node == null) {
            throw new LogicException("点位不存在");
        }
        vm.setNodeId(node.getId());
        vm.setCityCode(node.getAreaCode() == null ? "0" : String.valueOf(node.getAreaCode()));
        vm.setAreaId(node.getAreaCode() == null ? 0 : node.getAreaCode());
        vm.setBusinessId(node.getBusinessId());
        vm.setRegionId(node.getRegionId());
        vm.setOwnerId(node.getOwnerId());
        vm.setOwnerName(node.getOwnerName());
        return this.updateById(vm);
    }

    private VmListVO toListVO(VendingMachineEntity vm,
                              Map<Long, NodeEntity> nodeMap,
                              Map<Long, RegionEntity> regionMap,
                              Map<Integer, VmTypeEntity> typeMap) {
        VmListVO vo = new VmListVO();
        vo.setId(vm.getId() == null ? "" : String.valueOf(vm.getId()));
        vo.setVmType(vm.getVmType());
        vo.setInnerCode(vm.getInnerCode());
        vo.setNodeId(vm.getNodeId() == null ? "" : String.valueOf(vm.getNodeId()));
        vo.setVmStatus(vm.getVmStatus());
        vo.setLastSupplyTime(vm.getLastSupplyTime());
        vo.setBusinessId(vm.getBusinessId());
        vo.setRegionId(vm.getRegionId() == null ? "" : String.valueOf(vm.getRegionId()));
        vo.setFault(false);
        vo.setOwnerName(vm.getOwnerName() == null ? "" : vm.getOwnerName());

        NodeEntity node = nodeMap.get(vm.getNodeId());
        VmListVO.NodeInfo nodeInfo = new VmListVO.NodeInfo();
        if (node != null) {
            nodeInfo.setId(String.valueOf(node.getId()));
            nodeInfo.setName(node.getName() == null ? "" : node.getName());
            nodeInfo.setAddr(node.getAddr() == null ? "" : node.getAddr());
        }
        vo.setNode(nodeInfo);

        RegionEntity region = regionMap.get(vm.getRegionId());
        VmListVO.RegionInfo regionInfo = new VmListVO.RegionInfo();
        if (region != null) {
            regionInfo.setId(String.valueOf(region.getId()));
            regionInfo.setName(region.getName() == null ? "" : region.getName());
            regionInfo.setNodeCount(region.getNodeCount() == null ? 0 : region.getNodeCount());
        }
        vo.setRegion(regionInfo);

        VmTypeEntity type = typeMap.get(vm.getVmType());
        VmListVO.TypeInfo typeInfo = new VmListVO.TypeInfo();
        if (type != null) {
            typeInfo.setName(type.getName() == null ? "" : type.getName());
            typeInfo.setChannelMaxCapacity(type.getChannelMaxCapacity() == null ? 0 : type.getChannelMaxCapacity());
        }
        vo.setType(typeInfo);
        return vo;
    }

    private List<ChannelEntity> buildChannels(VendingMachineEntity vm, VmTypeEntity vmType) {
        int rows = vmType.getVmRow() == null ? 0 : vmType.getVmRow();
        int cols = vmType.getVmCol() == null ? 0 : vmType.getVmCol();
        int maxCapacity = vmType.getChannelMaxCapacity() == null ? 0 : vmType.getChannelMaxCapacity();
        List<ChannelEntity> channels = new ArrayList<>(Math.max(rows * cols, 0));
        for (int row = 1; row <= rows; row++) {
            for (int col = 1; col <= cols; col++) {
                ChannelEntity channel = new ChannelEntity();
                channel.setChannelCode(row + "-" + col);
                channel.setSkuId(0L);
                channel.setVmId(vm.getId());
                channel.setInnerCode(vm.getInnerCode());
                channel.setMaxCapacity(maxCapacity);
                channel.setPrice(0);
                channel.setCurrentCapacity(0);
                channels.add(channel);
            }
        }
        return channels;
    }
}
