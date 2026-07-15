package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.ChannelDao;
import com.dkd.dao.SkuDao;
import com.dkd.entity.ChannelEntity;
import com.dkd.entity.SkuEntity;
import com.dkd.exception.LogicException;
import com.dkd.http.request.ChannelConfigReq;
import com.dkd.service.ChannelService;
import com.dkd.vo.ChannelSkuVO;
import com.dkd.vo.ChannelVO;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChannelServiceImpl
        extends ServiceImpl<ChannelDao, ChannelEntity>
        implements ChannelService {

    private final SkuDao skuDao;

    @Override
    public List<ChannelVO> channelList(String innerCode) {
        if (Strings.isNullOrEmpty(innerCode)) {
            throw new LogicException("售货机编号不能为空");
        }
        List<ChannelEntity> channels = this.list(Wrappers.<ChannelEntity>lambdaQuery()
                .eq(ChannelEntity::getInnerCode, innerCode)
                .orderByAsc(ChannelEntity::getChannelId));
        if (CollectionUtils.isEmpty(channels)) {
            return Collections.emptyList();
        }

        Set<Long> skuIds = channels.stream()
                .map(ChannelEntity::getSkuId)
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .collect(Collectors.toSet());

        Map<Long, SkuEntity> skuMap = CollectionUtils.isEmpty(skuIds)
                ? Collections.emptyMap()
                : skuDao.selectBatchIds(skuIds).stream()
                .collect(Collectors.toMap(SkuEntity::getSkuId, sku -> sku, (a, b) -> a));

        return channels.stream().map(channel -> toVO(channel, skuMap)).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean channelConfig(ChannelConfigReq req) {
        if (req == null || Strings.isNullOrEmpty(req.getInnerCode())) {
            throw new LogicException("售货机编号不能为空");
        }
        if (CollectionUtils.isEmpty(req.getChannelList())) {
            throw new LogicException("货道配置不能为空");
        }

        List<ChannelEntity> channels = this.list(Wrappers.<ChannelEntity>lambdaQuery()
                .eq(ChannelEntity::getInnerCode, req.getInnerCode()));
        if (CollectionUtils.isEmpty(channels)) {
            throw new LogicException("该售货机尚未初始化货道");
        }
        Map<String, ChannelEntity> channelMap = channels.stream()
                .collect(Collectors.toMap(ChannelEntity::getChannelCode, Function.identity(), (a, b) -> a));

        Set<Long> skuIds = req.getChannelList().stream()
                .map(ChannelConfigReq.ChannelItem::getSkuId)
                .filter(id -> !Strings.isNullOrEmpty(id))
                .map(Long::valueOf)
                .filter(id -> id > 0)
                .collect(Collectors.toSet());
        Map<Long, SkuEntity> skuMap = CollectionUtils.isEmpty(skuIds)
                ? Collections.emptyMap()
                : skuDao.selectBatchIds(skuIds).stream()
                .collect(Collectors.toMap(SkuEntity::getSkuId, sku -> sku, (a, b) -> a));

        for (ChannelConfigReq.ChannelItem item : req.getChannelList()) {
            if (Strings.isNullOrEmpty(item.getChannelCode())) {
                continue;
            }
            ChannelEntity channel = channelMap.get(item.getChannelCode());
            if (channel == null) {
                throw new LogicException("货道不存在: " + item.getChannelCode());
            }
            long skuId = Strings.isNullOrEmpty(item.getSkuId()) ? 0L : Long.parseLong(item.getSkuId());
            if (skuId <= 0) {
                channel.setSkuId(0L);
                channel.setPrice(0);
                channel.setCurrentCapacity(0);
            } else {
                SkuEntity sku = skuMap.get(skuId);
                if (sku == null) {
                    throw new LogicException("商品不存在: " + skuId);
                }
                // 更换商品时清空当前库存
                if (!Objects.equals(channel.getSkuId(), skuId)) {
                    channel.setCurrentCapacity(0);
                }
                channel.setSkuId(skuId);
                channel.setPrice(sku.getPrice() == null ? 0 : sku.getPrice());
            }
        }
        return this.updateBatchById(channels);
    }

    private ChannelVO toVO(ChannelEntity channel, Map<Long, SkuEntity> skuMap) {
        ChannelVO vo = new ChannelVO();
        vo.setChannelId(String.valueOf(channel.getChannelId()));
        vo.setChannelCode(channel.getChannelCode());
        vo.setCurrentCapacity(channel.getCurrentCapacity() == null ? 0 : channel.getCurrentCapacity());
        vo.setMaxCapacity(channel.getMaxCapacity() == null ? 0 : channel.getMaxCapacity());

        Long skuId = channel.getSkuId();
        if (skuId == null || skuId <= 0) {
            vo.setSkuId("0");
            vo.setSku(null);
            return vo;
        }

        vo.setSkuId(String.valueOf(skuId));
        SkuEntity sku = skuMap.get(skuId);
        if (sku != null) {
            ChannelSkuVO skuVO = new ChannelSkuVO();
            skuVO.setSkuName(sku.getSkuName());
            skuVO.setSkuImage(sku.getSkuImage());
            vo.setSku(skuVO);
        } else {
            vo.setSku(null);
        }
        return vo;
    }
}
