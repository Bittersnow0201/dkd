package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.NodeEntity;
import com.dkd.vo.NodeCollectVO;
import com.dkd.vo.NodeVO;
import com.dkd.vo.NodeVmDetailVO;
import com.dkd.vo.Pager;

import java.util.List;

public interface NodeService extends IService<NodeEntity> {

    Pager<NodeVO> search(Long pageIndex, Long pageSize, String name, Long regionId, Integer businessId);

    //update-begin---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理功能-----------
    /**
     * 新增点位
     */
    Boolean addNode(NodeEntity node);

    /**
     * 修改点位
     */
    Boolean updateNode(Long id, NodeEntity node);

    /**
     * 删除点位
     */
    Boolean deleteNode(Long id);

    /**
     * 获取点位下的售货机列表
     */
    List<NodeVmDetailVO> getVmList(Long nodeId);
    //update-end---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理功能-----------

    /**
     * 合作商点位汇总统计
     */
    List<NodeCollectVO> nodeCollect();
}
