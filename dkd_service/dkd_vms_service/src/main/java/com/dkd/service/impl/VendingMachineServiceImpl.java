package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.VendingMachineDao;
import com.dkd.entity.NodeEntity;
import com.dkd.entity.RegionEntity;
import com.dkd.entity.VendingMachineEntity;
import com.dkd.entity.VmTypeEntity;
import com.dkd.service.NodeService;
import com.dkd.service.RegionService;
import com.dkd.service.VendingMachineService;
import com.dkd.service.VmTypeService;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VendingMachineServiceImpl
        extends ServiceImpl<VendingMachineDao, VendingMachineEntity>
        implements VendingMachineService {

    private final VmTypeService vmTypeService;
    private final NodeService nodeService;
    private final RegionService regionService;

    @Override
    public Pager<VendingMachineEntity> search(long pageIndex, long pageSize, Integer status, String innerCode) {
        Page<VendingMachineEntity> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<VendingMachineEntity> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(VendingMachineEntity::getVmStatus, status);
        }
        if (!Strings.isNullOrEmpty(innerCode)) {
            qw.like(VendingMachineEntity::getInnerCode, innerCode);
        }
        qw.orderByDesc(VendingMachineEntity::getId);
        this.page(page, qw);
        fillAssociations(page.getRecords());
        return Pager.build(page);
    }

    private void fillAssociations(List<VendingMachineEntity> records) {
        if (records == null || records.isEmpty()) {
            return;
        }

        List<Integer> typeIds = records.stream().map(VendingMachineEntity::getVmType)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Integer, VmTypeEntity> typeMap = typeIds.isEmpty() ? new HashMap<>()
                : vmTypeService.listByIds(typeIds).stream()
                .collect(Collectors.toMap(VmTypeEntity::getTypeId, t -> t, (a, b) -> a));

        List<Long> nodeIds = records.stream().map(VendingMachineEntity::getNodeId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, NodeEntity> nodeMap = nodeIds.isEmpty() ? new HashMap<>()
                : nodeService.listByIds(nodeIds).stream()
                .collect(Collectors.toMap(NodeEntity::getId, n -> n, (a, b) -> a));

        List<Long> regionIds = records.stream().map(VendingMachineEntity::getRegionId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, RegionEntity> regionMap = regionIds.isEmpty() ? new HashMap<>()
                : regionService.listByIds(regionIds).stream()
                .collect(Collectors.toMap(RegionEntity::getId, r -> r, (a, b) -> a));

        for (VendingMachineEntity vm : records) {
            if (vm.getVmType() != null) {
                vm.setType(typeMap.get(vm.getVmType()));
            }
            if (vm.getType() == null) {
                VmTypeEntity emptyType = new VmTypeEntity();
                emptyType.setName("");
                emptyType.setChannelMaxCapacity(0);
                vm.setType(emptyType);
            }

            NodeEntity node = vm.getNodeId() != null ? nodeMap.get(vm.getNodeId()) : null;
            if (node == null) {
                node = new NodeEntity();
                node.setId(vm.getNodeId());
                node.setName("");
                node.setAddr("");
            } else if (node.getAddr() == null) {
                node.setAddr("");
            }
            vm.setNode(node);

            RegionEntity region = vm.getRegionId() != null ? regionMap.get(vm.getRegionId()) : null;
            if (region == null) {
                region = new RegionEntity();
                region.setId(vm.getRegionId());
                region.setName("");
                region.setNodeCount(0);
            }
            vm.setRegion(region);

            // status-service 未接入时默认全部正常，页面可正常渲染
            Map<String, Boolean> status = new HashMap<>();
            status.put("10001", true);
            status.put("10002", true);
            status.put("10003", true);
            vm.setStatus(status);
            vm.setFault(false);
        }
    }
}
