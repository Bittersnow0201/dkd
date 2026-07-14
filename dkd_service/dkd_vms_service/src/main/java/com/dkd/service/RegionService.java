package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.RegionEntity;
import com.dkd.vo.Pager;
import com.dkd.vo.RegionVO;

/**
 * 区域管理服务接口
 */
public interface RegionService extends IService<RegionEntity> {

    /**
     * 分页搜索区域
     * @param pageIndex 当前页码
     * @param pageSize 每页数量
     * @param name 区域名称（模糊搜索）
     * @return 分页结果
     */
    Pager<RegionVO> search(long pageIndex, long pageSize, String name);

    /**
     * 根据ID获取区域详情
     * @param id 区域ID
     * @return 区域VO
     */
    RegionVO getRegionById(Long id);

    /**
     * 新增区域
     * @param regionEntity 区域实体
     * @return 是否成功
     */
    Boolean addRegion(RegionEntity regionEntity);

    /**
     * 修改区域
     * @param id 区域ID
     * @param regionEntity 区域实体
     * @return 是否成功
     */
    Boolean updateRegion(Long id, RegionEntity regionEntity);

    /**
     * 删除区域（逻辑删除）
     * @param id 区域ID
     * @return 是否成功
     */
    Boolean deleteRegion(Long id);
}
