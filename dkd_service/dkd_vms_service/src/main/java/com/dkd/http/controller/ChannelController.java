package com.dkd.http.controller;

import com.dkd.http.request.ChannelConfigReq;
import com.dkd.service.ChannelService;
import com.dkd.vo.ChannelVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/channel")
@RequiredArgsConstructor
public class ChannelController {

    private final ChannelService channelService;

    /** 获取售货机货道详情 */
    @GetMapping("/channelList/{innerCode}")
    public List<ChannelVO> channelList(@PathVariable String innerCode) {
        return channelService.channelList(innerCode);
    }

    /** 货道配置 */
    @PutMapping("/channelConfig")
    public boolean channelConfig(@RequestBody ChannelConfigReq req) {
        return channelService.channelConfig(req);
    }
}
