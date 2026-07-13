package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.BusinessDao;
import com.dkd.entity.BusinessEntity;
import com.dkd.exception.LogicException;
import com.dkd.service.BusinessTypeService;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusinessTypeServiceImpl
        extends ServiceImpl<BusinessDao, BusinessEntity>
        implements BusinessTypeService {

    @Override
    public Pager<BusinessEntity> search(Long pageIndex, Long pageSize, String name) {
        Page<BusinessEntity> page = new Page<>(pageIndex, pageSize);
        this.page(page, Wrappers.<BusinessEntity>lambdaQuery()
                .like(!Strings.isNullOrEmpty(name), BusinessEntity::getName, name)
                .orderByDesc(BusinessEntity::getId));
        page.getRecords().forEach(this::fillNodeCount);
        return Pager.build(page);
    }

    @Override
    public List<BusinessEntity> listAll() {
        return this.list(Wrappers.<BusinessEntity>lambdaQuery()
                .orderByAsc(BusinessEntity::getId));
    }

    @Override
    public BusinessEntity getDetail(Integer id) {
        BusinessEntity entity = this.getById(id);
        if (entity == null) {
            throw new LogicException("商圈不存在");
        }
        fillNodeCount(entity);
        return entity;
    }

    @Override
    public String getNameById(Integer id) {
        return getDetail(id).getName();
    }

    @Override
    public boolean create(String name) {
        checkName(name);
        BusinessEntity entity = new BusinessEntity();
        entity.setName(name);
        return this.save(entity);
    }

    @Override
    public boolean update(Integer id, String name) {
        checkName(name);
        BusinessEntity entity = getDetail(id);
        entity.setName(name);
        return this.updateById(entity);
    }

    @Override
    public boolean remove(Integer id) {
        getDetail(id);
        Integer nodeCount = this.baseMapper.countNodesByBusinessId(id);
        if (nodeCount != null && nodeCount > 0) {
            throw new LogicException("该商圈下存在点位，无法删除");
        }
        return this.removeById(id);
    }

    private void checkName(String name) {
        if (Strings.isNullOrEmpty(name)) {
            throw new LogicException("商圈名称不能为空");
        }
    }

    private void fillNodeCount(BusinessEntity entity) {
        Integer count = this.baseMapper.countNodesByBusinessId(entity.getId());
        entity.setNodeCount(count == null ? 0 : count);
    }
}