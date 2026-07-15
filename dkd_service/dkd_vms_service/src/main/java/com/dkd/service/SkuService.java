package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.SkuEntity;
import com.dkd.vo.BusinessTopSkuVO;
import com.dkd.vo.Pager;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SkuService extends IService<SkuEntity> {

    Pager<SkuEntity> findPage(long pageIndex, long pageSize, Integer classId, String skuName);

    boolean update(SkuEntity skuEntity);

    /**
     * 删除商品
     */
    boolean remove(Long skuId);

    /**
     * 商圈销量前10商品（补货推荐）
     */
    List<BusinessTopSkuVO> businessTop10(Integer businessId);

    /**
     * 从 Excel 批量导入商品，返回成功条数
     */
    int importFromExcel(MultipartFile file);
}
