package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.BusinessEntity;
import com.dkd.vo.Pager;

import java.util.List;

public interface BusinessTypeService extends IService<BusinessEntity> {

    Pager<BusinessEntity> search(Long pageIndex, Long pageSize, String name);

    List<BusinessEntity> listAll();

    BusinessEntity getDetail(Integer id);

    String getNameById(Integer id);

    boolean create(String name);

    boolean update(Integer id, String name);

    boolean remove(Integer id);
}