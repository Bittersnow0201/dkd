package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.RegionDao;
import com.dkd.entity.RegionEntity;
import com.dkd.service.RegionService;
import com.dkd.vo.Pager;
import com.dkd.vo.RegionVO;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 区域管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegionServiceImpl extends ServiceImpl<RegionDao, RegionEntity> implements RegionService {

    @Override
    public Pager<RegionVO> search(long pageIndex, long pageSize, String name) {
        Page<RegionEntity> page = new Page<>(pageIndex, pageSize);
        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RegionEntity> wrapper =
                Wrappers.<RegionEntity>lambdaQuery();
        if (!Strings.isNullOrEmpty(name)) {
            wrapper.like(RegionEntity::getName, name);
        }
        wrapper.orderByAsc(RegionEntity::getId);

        // 执行分页查询
        Page<RegionEntity> resultPage = this.page(page, wrapper);

        // 转换为VO
        List<RegionVO> voList = resultPage.getRecords().stream()
                .map(entity -> {
                    RegionVO vo = new RegionVO();
                    BeanUtils.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());

        // 构建分页结果
        Pager<RegionVO> pager = new Pager<>();
        pager.setPageIndex(resultPage.getCurrent());
        pager.setPageSize(resultPage.getSize());
        pager.setTotalCount(resultPage.getTotal());
        pager.setCurrentPageRecords(voList);

        return pager;
    }

    @Override
    public RegionVO getRegionById(Long id) {
        RegionEntity regionEntity = this.getById(id);
        if (regionEntity == null) {
            return null;
        }
        RegionVO vo = new RegionVO();
        BeanUtils.copyProperties(regionEntity, vo);
        return vo;
    }

    @Override
    public Boolean addRegion(RegionEntity regionEntity) {
        return this.save(regionEntity);
    }

    @Override
    public Boolean updateRegion(Long id, RegionEntity regionEntity) {
        RegionEntity dbRegion = this.getById(id);
        if (dbRegion == null) {
            return false;
        }
        LambdaUpdateWrapper<RegionEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RegionEntity::getId, id);
        if (!Strings.isNullOrEmpty(regionEntity.getName())) {
            wrapper.set(RegionEntity::getName, regionEntity.getName());
        }
        if (regionEntity.getRemark() != null) {
            wrapper.set(RegionEntity::getRemark, regionEntity.getRemark());
        }
        return this.update(wrapper);
    }

    @Override
    public Boolean deleteRegion(Long id) {
        return this.removeById(id);
    }
}
