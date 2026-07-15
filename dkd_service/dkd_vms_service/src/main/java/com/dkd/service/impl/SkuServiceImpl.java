package com.dkd.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.SkuDao;
import com.dkd.entity.SkuClassEntity;
import com.dkd.entity.SkuEntity;
import com.dkd.exception.LogicException;
import com.dkd.http.vo.SkuImportRow;
import com.dkd.service.SkuClassService;
import com.dkd.service.SkuService;
import com.dkd.vo.BusinessTopSkuVO;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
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

    @Override
    public boolean remove(Long skuId) {
        if (skuId == null) {
            throw new LogicException("商品Id不能为空");
        }
        SkuEntity entity = this.getById(skuId);
        if (entity == null) {
            throw new LogicException("商品不存在");
        }
        Integer channelCount = this.baseMapper.countChannelBySkuId(skuId);
        if (channelCount != null && channelCount > 0) {
            throw new LogicException("该商品已配置到货道，无法删除");
        }
        return this.removeById(skuId);
    }

    @Override
    public List<BusinessTopSkuVO> businessTop10(Integer businessId) {
        if (businessId == null) {
            throw new LogicException("商圈Id不能为空");
        }
        try {
            List<BusinessTopSkuVO> topList = this.baseMapper.selectBusinessTop10(businessId);
            if (!CollectionUtils.isEmpty(topList)) {
                return topList;
            }
        } catch (Exception e) {
            log.warn("查询商圈销量前10失败，回退为商品列表推荐, businessId={}", businessId, e);
        }
        // 无销量数据时，回退返回商品库前10
        return this.list(Wrappers.<SkuEntity>lambdaQuery()
                        .orderByAsc(SkuEntity::getSkuId)
                        .last("LIMIT 10"))
                .stream()
                .map(sku -> {
                    BusinessTopSkuVO vo = new BusinessTopSkuVO();
                    vo.setSkuId(String.valueOf(sku.getSkuId()));
                    vo.setSkuName(sku.getSkuName());
                    vo.setImage(sku.getSkuImage());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importFromExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new LogicException("上传文件不能为空");
        }
        String filename = file.getOriginalFilename();
        if (!StringUtils.hasText(filename)
                || (!filename.toLowerCase(Locale.ROOT).endsWith(".xls")
                && !filename.toLowerCase(Locale.ROOT).endsWith(".xlsx"))) {
            throw new LogicException("仅支持 xls、xlsx 格式文件");
        }

        List<SkuImportRow> rows;
        try (InputStream inputStream = file.getInputStream()) {
            rows = EasyExcel.read(inputStream)
                    .head(SkuImportRow.class)
                    .sheet()
                    .doReadSync();
        } catch (Exception e) {
            log.error("解析商品导入 Excel 失败", e);
            throw new LogicException("Excel 解析失败，请检查模板格式");
        }

        if (CollectionUtils.isEmpty(rows)) {
            throw new LogicException("Excel 中没有可导入的数据");
        }

        Map<Integer, SkuClassEntity> classById = new HashMap<>();
        Map<String, SkuClassEntity> classByName = new HashMap<>();
        for (SkuClassEntity skuClass : skuClassService.list()) {
            classById.put(skuClass.getClassId(), skuClass);
            if (StringUtils.hasText(skuClass.getClassName())) {
                classByName.put(skuClass.getClassName().trim(), skuClass);
            }
        }

        List<SkuEntity> entities = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            SkuImportRow row = rows.get(i);
            int excelRow = i + 2;
            if (isBlankRow(row)) {
                continue;
            }
            entities.add(toEntity(row, excelRow, classById, classByName));
        }

        if (entities.isEmpty()) {
            throw new LogicException("Excel 中没有可导入的数据");
        }

        this.saveBatch(entities);
        return entities.size();
    }

    private boolean isBlankRow(SkuImportRow row) {
        return !StringUtils.hasText(row.getSkuName())
                && !StringUtils.hasText(row.getClassValue())
                && !StringUtils.hasText(row.getSkuImage())
                && !StringUtils.hasText(row.getPrice())
                && !StringUtils.hasText(row.getUnit())
                && !StringUtils.hasText(row.getBrandName());
    }

    private SkuEntity toEntity(
            SkuImportRow row,
            int excelRow,
            Map<Integer, SkuClassEntity> classById,
            Map<String, SkuClassEntity> classByName) {
        if (!StringUtils.hasText(row.getSkuName())) {
            throw new LogicException("第" + excelRow + "行：商品名称不能为空");
        }
        if (!StringUtils.hasText(row.getClassValue())) {
            throw new LogicException("第" + excelRow + "行：类别不能为空");
        }
        if (!StringUtils.hasText(row.getBrandName())) {
            throw new LogicException("第" + excelRow + "行：品牌不能为空");
        }
        if (!StringUtils.hasText(row.getUnit())) {
            throw new LogicException("第" + excelRow + "行：净含量不能为空");
        }
        if (!StringUtils.hasText(row.getPrice())) {
            throw new LogicException("第" + excelRow + "行：价格不能为空");
        }

        Integer classId = resolveClassId(row.getClassValue().trim(), excelRow, classById, classByName);
        Integer price = parsePrice(row.getPrice().trim(), excelRow);
        if (price <= 0) {
            throw new LogicException("第" + excelRow + "行：价格必须大于0");
        }

        SkuEntity entity = new SkuEntity();
        entity.setSkuName(row.getSkuName().trim());
        entity.setClassId(classId);
        entity.setSkuImage(StringUtils.hasText(row.getSkuImage()) ? row.getSkuImage().trim() : "");
        entity.setPrice(price);
        entity.setUnit(row.getUnit().trim());
        entity.setBrandName(row.getBrandName().trim());
        entity.setDiscount(false);
        return entity;
    }

    /**
     * 整数按「分」解析（与模板一致）；带有效小数按「元」转分。
     * 例如：300 / 300.0 → 300分；4.5 → 450分。
     */
    private Integer parsePrice(String priceText, int excelRow) {
        try {
            BigDecimal amount = new BigDecimal(priceText);
            BigDecimal normalized = amount.stripTrailingZeros();
            if (normalized.scale() > 0) {
                return amount.multiply(BigDecimal.valueOf(100))
                        .setScale(0, RoundingMode.HALF_UP)
                        .intValueExact();
            }
            return amount.setScale(0, RoundingMode.HALF_UP).intValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            throw new LogicException("第" + excelRow + "行：价格格式不正确");
        }
    }

    private Integer resolveClassId(
            String classValue,
            int excelRow,
            Map<Integer, SkuClassEntity> classById,
            Map<String, SkuClassEntity> classByName) {
        if (classValue.matches("\\d+")) {
            Integer classId = Integer.valueOf(classValue);
            if (!classById.containsKey(classId)) {
                throw new LogicException("第" + excelRow + "行：类别Id不存在(" + classValue + ")");
            }
            return classId;
        }
        SkuClassEntity byName = classByName.get(classValue);
        if (byName == null) {
            throw new LogicException("第" + excelRow + "行：类别不存在(" + classValue + ")");
        }
        return byName.getClassId();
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
