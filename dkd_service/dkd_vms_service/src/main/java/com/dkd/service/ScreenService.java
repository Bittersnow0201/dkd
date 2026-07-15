package com.dkd.service;

import com.dkd.vo.SkuListVO;
import com.dkd.vo.VmSearchVO;

import java.util.List;
import java.util.Map;

public interface ScreenService {

    List<SkuListVO> getSkuList(String innerCode);

    SkuListVO getSkuDetail(Long skuId);

    List<VmSearchVO> searchNearby(Map<String, Object> params);
}
