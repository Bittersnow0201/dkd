package com.dkd.http.controller;

import com.dkd.entity.NodeEntity;
import com.dkd.service.NodeService;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/node")
@RequiredArgsConstructor
public class NodeController {

    private final NodeService nodeService;

    @GetMapping("/search")
    public Pager<NodeEntity> search(
            @RequestParam(defaultValue = "1") Long pageIndex,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long regionId,
            @RequestParam(required = false) Integer businessId) {
        return nodeService.search(pageIndex, pageSize, name, regionId, businessId);
    }
}
