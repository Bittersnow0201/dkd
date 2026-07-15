package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.VendingMachineEntity;
import com.dkd.http.request.CreateVmReq;
import com.dkd.vo.Pager;
import com.dkd.vo.VmListVO;

public interface VendingMachineService extends IService<VendingMachineEntity> {

    /**
     * 搜索售货机（分页列表）
     */
    Pager<VmListVO> search(long pageIndex, long pageSize, Integer status, String innerCode);

    /**
     * 新增售货机（并初始化货道）
     */
    boolean create(CreateVmReq req);

    /**
     * 修改售货机点位
     */
    boolean updateNode(Long id, Long nodeId);
}
