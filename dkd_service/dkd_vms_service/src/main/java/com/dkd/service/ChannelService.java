package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.ChannelEntity;
import com.dkd.http.request.ChannelConfigReq;
import com.dkd.vo.ChannelVO;

import java.util.List;

public interface ChannelService extends IService<ChannelEntity> {

    /**
     * 获取售货机货道详情
     */
    List<ChannelVO> channelList(String innerCode);

    /**
     * 货道配置（更新货道商品）
     */
    boolean channelConfig(ChannelConfigReq req);
}
