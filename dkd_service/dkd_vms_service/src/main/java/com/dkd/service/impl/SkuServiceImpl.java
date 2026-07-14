package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.SkuDao;
import com.dkd.entity.SkuClassEntity;
import com.dkd.entity.SkuEntity;
import com.dkd.service.SkuClassService;
import com.dkd.service.SkuService;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkuServiceImpl extends ServiceImpl<SkuDao, SkuEntity> implements SkuService {

    private final SkuClassService skuClassService;

    @Override
    public Pager<SkuEntity> findPage(long pageIndex, long pageSize, Integer classId, String skuName) {
        Page<SkuEntity> page = new Page<>(pageIndex, pageSize);

        LambdaQueryWrapper<SkuEntity> qw = new LambdaQueryWrapper<>();
        if (!Strings.isNullOrEmpty(skuName)) {
            qw.like(SkuEntity::getSkuName, skuName);
        }
        if (classId != null && classId > 0) {
            qw.eq(SkuEntity::getClassId, classId);
        }
        this.page(page, qw);
        fillSkuClass(page.getRecords());

        return Pager.build(page);
    }

    @Override
    public boolean update(SkuEntity skuEntity) {
        UpdateWrapper<SkuEntity> uw = new UpdateWrapper<>();
        uw.lambda()
                .set(SkuEntity::getClassId, skuEntity.getClassId())
                .set(SkuEntity::getSkuName, skuEntity.getSkuName())
                .set(SkuEntity::getUnit, skuEntity.getUnit())
                .set(SkuEntity::getSkuImage, skuEntity.getSkuImage())
                .set(SkuEntity::getPrice, skuEntity.getPrice())
                .set(SkuEntity::getBrandName, skuEntity.getBrandName())
                .eq(SkuEntity::getSkuId, skuEntity.getSkuId());
        return this.update(uw);
    }

    private void fillSkuClass(List<SkuEntity> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        List<Integer> classIds = records.stream()
                .map(SkuEntity::getClassId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (classIds.isEmpty()) {
            return;
        }
        Map<Integer, SkuClassEntity> classMap = skuClassService.listByIds(classIds).stream()
                .collect(Collectors.toMap(SkuClassEntity::getClassId, skuClass -> skuClass));
        records.forEach(sku -> sku.setSkuClass(classMap.get(sku.getClassId())));
    }
}
