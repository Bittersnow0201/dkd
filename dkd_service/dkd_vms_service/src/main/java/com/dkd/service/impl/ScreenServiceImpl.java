package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dkd.config.constant.VmStatus;
import com.dkd.dao.ChannelDao;
import com.dkd.dao.NodeDao;
import com.dkd.dao.SkuDao;
import com.dkd.dao.VmDao;
import com.dkd.dao.VmTypeDao;
import com.dkd.entity.ChannelEntity;
import com.dkd.entity.NodeEntity;
import com.dkd.entity.SkuEntity;
import com.dkd.entity.VmEntity;
import com.dkd.entity.VmTypeEntity;
import com.dkd.service.ScreenService;
import com.dkd.vo.SkuListVO;
import com.dkd.vo.VmSearchVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScreenServiceImpl implements ScreenService {

    private final ChannelDao channelDao;
    private final SkuDao skuDao;
    private final VmDao vmDao;
    private final NodeDao nodeDao;
    private final VmTypeDao vmTypeDao;

    @Override
    public List<SkuListVO> getSkuList(String innerCode) {
        if (innerCode == null || innerCode.trim().isEmpty()) {
            return Collections.emptyList();
        }

        // 仅运营中的售货机可查看商品列表
        VmEntity vm = vmDao.selectOne(
                Wrappers.<VmEntity>lambdaQuery()
                        .eq(VmEntity::getInnerCode, innerCode)
                        .eq(VmEntity::getVmStatus, VmStatus.VM_STATUS_RUNNING));
        if (vm == null) return Collections.emptyList();

        List<ChannelEntity> channels = channelDao.selectList(
                Wrappers.<ChannelEntity>lambdaQuery()
                        .eq(ChannelEntity::getInnerCode, innerCode)
                        .orderByAsc(ChannelEntity::getChannelCode));

        if (channels.isEmpty()) return Collections.emptyList();

        Map<Long, SkuEntity> skuMap = channels.stream()
                .map(ChannelEntity::getSkuId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .collect(Collectors.toMap(Function.identity(),
                        skuDao::selectById,
                        (a, b) -> a));

        return channels.stream()
                .filter(c -> c.getSkuId() != null && c.getSkuId() > 0)
                .map(c -> toSkuListVO(c, skuMap.get(c.getSkuId())))
                .collect(Collectors.toList());
    }

    @Override
    public SkuListVO getSkuDetail(Long skuId) {
        if (skuId == null) return null;
        SkuEntity sku = skuDao.selectById(skuId);
        if (sku == null) return null;

        SkuListVO vo = new SkuListVO();
        vo.setSkuId(sku.getSkuId());
        vo.setSkuName(sku.getSkuName());
        vo.setImage(sku.getSkuImage());
        vo.setRealPrice(sku.getPrice());
        vo.setSoldOut(false);
        return vo;
    }

    @Override
    public List<VmSearchVO> searchNearby(Map<String, Object> params) {
        double lat = parseDouble(params.get("lat"));
        double lon = parseDouble(params.get("lon"));
        double distance = parseDouble(params.get("distance"));

        List<VmEntity> vms = vmDao.selectList(
                Wrappers.<VmEntity>lambdaQuery()
                        .eq(VmEntity::getVmStatus, VmStatus.VM_STATUS_RUNNING));

        if (vms.isEmpty()) return Collections.emptyList();

        Map<Long, NodeEntity> nodeMap = vms.stream()
                .map(VmEntity::getNodeId)
                .collect(Collectors.toList()).isEmpty() ? Collections.emptyMap()
                : nodeDao.selectBatchIds(
                        vms.stream().map(VmEntity::getNodeId).collect(Collectors.toList())
                ).stream().collect(Collectors.toMap(NodeEntity::getId, n -> n));

        Map<Integer, VmTypeEntity> typeMap = vmTypeDao.selectList(null).stream()
                .collect(Collectors.toMap(VmTypeEntity::getTypeId, t -> t));

        double distanceMeters = distance * 1000;

        return vms.stream()
                .map(vm -> toVmSearchVO(vm, nodeMap.get(vm.getNodeId()), typeMap.get(vm.getVmType()), lat, lon))
                .filter(vo -> vo.getDistance() != null && vo.getDistance() <= distanceMeters)
                .sorted((a, b) -> Double.compare(a.getDistance(), b.getDistance()))
                .collect(Collectors.toList());
    }

    private SkuListVO toSkuListVO(ChannelEntity channel, SkuEntity sku) {
        SkuListVO vo = new SkuListVO();
        vo.setSkuId(channel.getSkuId());
        vo.setSoldOut(channel.getCurrentCapacity() == null || channel.getCurrentCapacity() <= 0);
        if (sku != null) {
            vo.setSkuName(sku.getSkuName());
            vo.setImage(sku.getSkuImage());
        }
        vo.setRealPrice(channel.getPrice() != null && channel.getPrice() > 0
                ? channel.getPrice()
                : (sku != null ? sku.getPrice() : 0));
        return vo;
    }

    private VmSearchVO toVmSearchVO(VmEntity vm, NodeEntity node, VmTypeEntity type, double lat, double lon) {
        VmSearchVO vo = new VmSearchVO();
        vo.setInnerCode(vm.getInnerCode());

        if (node != null) {
            vo.setNodeName(node.getName());
            vo.setAddr(node.getAddr());
            String loc = node.getLat() != null && node.getLon() != null
                    ? node.getLat() + "," + node.getLon() : null;
            if (loc == null && vm.getLatitude() != null && vm.getLongitudes() != null
                    && vm.getLatitude() != 0 && vm.getLongitudes() != 0) {
                loc = vm.getLatitude() + "," + vm.getLongitudes();
            }
            vo.setLocation(loc);
        }

        if (type != null) {
            vo.setTypeName(type.getName());
        }

        String loc = vo.getLocation();
        if (loc != null && !loc.isEmpty()) {
            String[] parts = loc.split(",");
            vo.setDistance(haversine(lat, lon,
                    Double.parseDouble(parts[0]), Double.parseDouble(parts[1])));
        } else {
            vo.setDistance(Double.MAX_VALUE);
        }
        return vo;
    }

    private double parseDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return Double.parseDouble(value.toString());
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
