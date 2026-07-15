package com.dkd.http.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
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
import com.dkd.vo.SkuListVO;
import com.dkd.vo.VmSearchVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/vm")
@RequiredArgsConstructor
@Slf4j
public class ScreenController {

    private final ChannelDao channelDao;
    private final SkuDao skuDao;
    private final VmDao vmDao;
    private final NodeDao nodeDao;
    private final VmTypeDao vmTypeDao;

    /**
     * 获取售货机商品列表
     */
    @GetMapping("/skuList/{innerCode}")
    public List<SkuListVO> skuList(@PathVariable String innerCode) {
        if (innerCode == null || innerCode.trim().isEmpty()) {
            log.warn("skuList: 售货机编号为空");
            return Collections.emptyList();
        }

        LambdaQueryWrapper<ChannelEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(ChannelEntity::getInnerCode, innerCode);
        wrapper.orderByAsc(ChannelEntity::getChannelCode);
        List<ChannelEntity> channels = channelDao.selectList(wrapper);

        if (channels.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> skuIds = channels.stream()
                .map(ChannelEntity::getSkuId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toList());

        Map<Long, SkuEntity> skuMap = Collections.emptyMap();
        if (!skuIds.isEmpty()) {
            List<SkuEntity> skus = skuDao.selectBatchIds(skuIds);
            skuMap = skus.stream().collect(Collectors.toMap(SkuEntity::getSkuId, s -> s));
        }

        Map<Long, SkuEntity> finalSkuMap = skuMap;
        return channels.stream()
                .filter(c -> c.getSkuId() != null && c.getSkuId() > 0)
                .map(c -> {
                    SkuListVO vo = new SkuListVO();
                    vo.setSkuId(c.getSkuId());
                    vo.setSoldOut(c.getCurrentCapacity() == null || c.getCurrentCapacity() <= 0);

                    SkuEntity sku = finalSkuMap.get(c.getSkuId());
                    if (sku != null) {
                        vo.setSkuName(sku.getSkuName());
                        vo.setImage(sku.getSkuImage());
                    }
                    vo.setRealPrice(c.getPrice() != null && c.getPrice() > 0 ? c.getPrice() : (sku != null ? sku.getPrice() : 0));

                    return vo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 售货机商品详情
     */
    @GetMapping("/sku/{skuId}")
    public SkuListVO skuDetail(@PathVariable Long skuId) {
        if (skuId == null) {
            return null;
        }
        SkuEntity sku = skuDao.selectById(skuId);
        if (sku == null) {
            return null;
        }
        SkuListVO vo = new SkuListVO();
        vo.setSkuId(sku.getSkuId());
        vo.setSkuName(sku.getSkuName());
        vo.setImage(sku.getSkuImage());
        vo.setRealPrice(sku.getPrice());
        vo.setSoldOut(false);
        return vo;
    }

    /**
     * 搜索附近售货机
     */
    @PostMapping("/search")
    public List<VmSearchVO> searchNearby(@RequestBody Map<String, Object> params) {
        double lat = params.get("lat") instanceof Number ? ((Number) params.get("lat")).doubleValue() : Double.parseDouble(params.get("lat").toString());
        double lon = params.get("lon") instanceof Number ? ((Number) params.get("lon")).doubleValue() : Double.parseDouble(params.get("lon").toString());
        double distance = params.get("distance") instanceof Number ? ((Number) params.get("distance")).doubleValue() : Double.parseDouble(params.get("distance").toString());

        // 查询所有运营中的售货机
        List<VmEntity> vms = vmDao.selectList(
                Wrappers.<VmEntity>lambdaQuery()
                        .eq(VmEntity::getVmStatus, 1));

        if (vms.isEmpty()) {
            return Collections.emptyList();
        }

        // 批量查询节点和类型信息
        List<Long> nodeIds = vms.stream().map(VmEntity::getNodeId).collect(Collectors.toList());
        List<NodeEntity> nodes = nodeDao.selectBatchIds(nodeIds);
        Map<Long, NodeEntity> nodeMap = nodes.stream().collect(Collectors.toMap(NodeEntity::getId, n -> n));

        List<VmTypeEntity> types = vmTypeDao.selectList(null);
        Map<Integer, VmTypeEntity> typeMap = types.stream().collect(Collectors.toMap(VmTypeEntity::getTypeId, t -> t));

        double distanceMeters = distance * 1000;

        return vms.stream()
                .map(vm -> {
                    VmSearchVO vo = new VmSearchVO();
                    vo.setInnerCode(vm.getInnerCode());

                    // 获取节点信息
                    NodeEntity node = nodeMap.get(vm.getNodeId());
                    if (node != null) {
                        vo.setNodeName(node.getName());
                        vo.setAddr(node.getAddr());
                        // 优先用节点坐标，没有则用VM坐标
                        String nodeLat = node.getLat();
                        String nodeLon = node.getLon();
                        if (nodeLat != null && nodeLon != null && !nodeLat.isEmpty() && !nodeLon.isEmpty()) {
                            vo.setLocation(nodeLat + "," + nodeLon);
                        } else if (vm.getLatitude() != null && vm.getLongitudes() != null
                                && vm.getLatitude() != 0 && vm.getLongitudes() != 0) {
                            vo.setLocation(vm.getLatitude() + "," + vm.getLongitudes());
                        }
                    }

                    // 获取类型名称
                    VmTypeEntity type = typeMap.get(vm.getVmType());
                    if (type != null) {
                        vo.setTypeName(type.getName());
                    }

                    // 计算距离（使用节点坐标）
                    String loc = vo.getLocation();
                    if (loc != null && !loc.isEmpty()) {
                        String[] parts = loc.split(",");
                        double vmLat = Double.parseDouble(parts[0]);
                        double vmLon = Double.parseDouble(parts[1]);
                        vo.setDistance(haversine(lat, lon, vmLat, vmLon));
                    } else {
                        vo.setDistance(Double.MAX_VALUE);
                    }

                    return vo;
                })
                .filter(vo -> vo.getDistance() != null && vo.getDistance() <= distanceMeters)
                .sorted((a, b) -> Double.compare(a.getDistance(), b.getDistance()))
                .collect(Collectors.toList());
    }

    /**
     * 使用Haversine公式计算两点间距离（米）
     */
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
