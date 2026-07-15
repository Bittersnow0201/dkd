package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.StatusTypeDao;
import com.dkd.entity.StatusTypeEntity;
import com.dkd.service.StatusTypeService;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import org.springframework.stereotype.Service;

@Service
public class StatusTypeServiceImpl extends ServiceImpl<StatusTypeDao, StatusTypeEntity> implements StatusTypeService {

    @Override
    public Pager<StatusTypeEntity> search(long pageIndex, long pageSize, String descr) {
        Page<StatusTypeEntity> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<StatusTypeEntity> qw = new LambdaQueryWrapper<>();
        if (!Strings.isNullOrEmpty(descr)) {
            qw.and(w -> w.like(StatusTypeEntity::getDescr, descr)
                    .or()
                    .like(StatusTypeEntity::getStatusCode, descr));
        }
        qw.orderByAsc(StatusTypeEntity::getId);
        this.page(page, qw);
        return Pager.build(page);
    }
}
