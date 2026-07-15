package com.dkd.http.controller;

import com.dkd.service.ScreenService;
import com.dkd.vo.SkuListVO;
import com.dkd.vo.VmSearchVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/screen")
@RequiredArgsConstructor
@Slf4j
public class ScreenController {

    private final ScreenService screenService;

    @GetMapping("/skuList/{innerCode}")
    public List<SkuListVO> skuList(@PathVariable String innerCode) {
        return screenService.getSkuList(innerCode);
    }

    @GetMapping("/sku/{skuId}")
    public SkuListVO skuDetail(@PathVariable Long skuId) {
        return screenService.getSkuDetail(skuId);
    }

    @PostMapping("/search")
    public List<VmSearchVO> searchNearby(@RequestBody Map<String, Object> params) {
        return screenService.searchNearby(params);
    }
}
