package com.dkd.http.controller;

import com.dkd.entity.NodeEntity;
import com.dkd.service.NodeService;
import com.dkd.vo.NodeCollectVO;
import com.dkd.vo.NodeVO;
import com.dkd.vo.NodeVmDetailVO;
import com.dkd.vo.Pager;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/node")
@RequiredArgsConstructor
public class NodeController {

    private final NodeService nodeService;

    @GetMapping("/search")
    public Pager<NodeVO> search(
            @RequestParam(defaultValue = "1") Long pageIndex,
            @RequestParam(defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long regionId,
            @RequestParam(required = false) Integer businessId) {
        return nodeService.search(pageIndex, pageSize, name, regionId, businessId);
    }

    //update-begin---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理功能-----------
    @PostMapping
    public Boolean add(@RequestBody NodeEntity node) {
        return nodeService.addNode(node);
    }

    @PutMapping("/{id}")
    public Boolean update(@PathVariable Long id, @RequestBody NodeEntity node) {
        return nodeService.updateNode(id, node);
    }

    @DeleteMapping("/{id}")
    public Boolean delete(@PathVariable Long id) {
        return nodeService.deleteNode(id);
    }

    @GetMapping("/vmList/{id}")
    public List<NodeVmDetailVO> vmList(@PathVariable Long id) {
        return nodeService.getVmList(id);
    }
    //update-end---author:admin ---date:20260713  for：【帝可得】运营PC端-点位管理功能-----------

    /**
     * 合作商点位汇总统计
     */
    @GetMapping("/nodeCollect")
    public List<NodeCollectVO> nodeCollect() {
        return nodeService.nodeCollect();
    }

    /**
     * 获取点位总数
     */
    @GetMapping("/count")
    public Map<String, Long> count() {
        long total = nodeService.count();
        return java.util.Collections.singletonMap("count", total);
    }
}
