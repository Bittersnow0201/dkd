package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.VmTypeDao;
import com.dkd.entity.VmTypeEntity;
import com.dkd.exception.LogicException;
import com.dkd.service.VmTypeService;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import org.springframework.stereotype.Service;

@Service
public class VmTypeServiceImpl extends ServiceImpl<VmTypeDao, VmTypeEntity> implements VmTypeService {

    @Override
    public Pager<VmTypeEntity> search(long pageIndex, long pageSize, String name) {
        Page<VmTypeEntity> page = new Page<>(pageIndex, pageSize);
        this.page(page, Wrappers.<VmTypeEntity>lambdaQuery()
                .like(!Strings.isNullOrEmpty(name), VmTypeEntity::getName, name)
                .orderByAsc(VmTypeEntity::getTypeId));
        return Pager.build(page);
    }

    @Override
    public boolean delete(Integer typeId) {
        if (this.baseMapper.countVmByTypeId(typeId) > 0) {
            throw new LogicException("该售货机类型在使用");
        }
        return this.removeById(typeId);
    }
}
