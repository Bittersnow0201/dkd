package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.SkuClassDao;
import com.dkd.entity.SkuClassEntity;
import com.dkd.service.SkuClassService;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import org.springframework.stereotype.Service;

@Service
public class SkuClassServiceImpl extends ServiceImpl<SkuClassDao, SkuClassEntity> implements SkuClassService {

    @Override
    public Pager<SkuClassEntity> findPage(long pageIndex, long pageSize, String className) {
        Page<SkuClassEntity> page = new Page<>(pageIndex, pageSize);
        if (Strings.isNullOrEmpty(className)) {
            this.page(page);
        } else {
            LambdaQueryWrapper<SkuClassEntity> qw = new LambdaQueryWrapper<>();
            qw.like(SkuClassEntity::getClassName, className);
            this.page(page, qw);
        }
        return Pager.build(page);
    }
}
