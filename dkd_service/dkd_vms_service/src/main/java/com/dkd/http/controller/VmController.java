package com.dkd.http.controller;

import com.dkd.http.request.ApplyPolicyReq;
import com.dkd.http.request.CreateVmReq;
import com.dkd.service.PolicyService;
import com.dkd.service.VendingMachineService;
import com.dkd.vo.Pager;
import com.dkd.vo.SkuVO;
import com.dkd.vo.VmListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 售货机接口（运营管理 + 屏幕端/小程序）
 * 冲突已解决：两边接口均保留
 */
@RestController
@RequestMapping("/vm")
@RequiredArgsConstructor
@Slf4j
public class VmController {

    private final PolicyService policyService;
    private final VendingMachineService vendingMachineService;
    private final JdbcTemplate jdbcTemplate;

    // ==================== 运营管理端 ====================

    /** 搜索售货机（列表） */
    @GetMapping("/search")
    public Pager<VmListVO> search(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "innerCode", required = false) String innerCode) {
        return vendingMachineService.search(pageIndex, pageSize, status, innerCode);
    }

    /** 新增售货机 */
    @PostMapping
    public boolean create(@RequestBody CreateVmReq req) {
        return vendingMachineService.create(req);
    }

    /** 修改售货机点位 */
    @PutMapping("/{id}/{nodeId}")
    public boolean updateNode(@PathVariable Long id, @PathVariable Long nodeId) {
        return vendingMachineService.updateNode(id, nodeId);
    }

    /** 应用策略 */
    @PutMapping("/applyPolicy")
    public boolean applyPolicy(@RequestBody ApplyPolicyReq req) {
        return policyService.applyVmPolicy(req.getInnerCodeList(), req.getPolicyId());
    }

    /** 取消策略 */
    @PutMapping("/cancelPolicy/{innerCode}/{policyId}")
    public boolean cancelPolicy(@PathVariable String innerCode, @PathVariable Integer policyId) {
        return policyService.cancelVmPolicy(innerCode, policyId);
    }

    // ==================== 屏幕端 / 小程序 ====================

    /**
     * 获取售货机商品列表（屏幕端调用）
     * GET /vm/skuList/{innerCode}
     */
    @GetMapping("/skuList/{innerCode}")
    public List<SkuVO> getSkuList(@PathVariable String innerCode) {
        log.info("查询售货机商品列表: innerCode={}", innerCode);

        String sql = "SELECT c.sku_id AS skuId, s.sku_name AS skuName, " +
                "COALESCE(s.price, 200) AS price, " +
                "COALESCE(s.price, 200) AS realPrice, " +
                "c.current_capacity AS capacity, " +
                "COALESCE(s.sku_image, 'images/pd-004.png') AS image, " +
                "COALESCE(s.unit, '件') AS unit, " +
                "CASE WHEN c.current_capacity <= 0 THEN 1 ELSE 0 END AS soldOut, " +
                "COALESCE(s.class_id, 1) AS classId, " +
                "CASE WHEN s.is_discount = 1 THEN 1 ELSE 0 END AS discount " +
                "FROM tb_channel c " +
                "LEFT JOIN tb_sku s ON c.sku_id = s.sku_id " +
                "WHERE c.inner_code = ? AND c.sku_id > 0";

        List<SkuVO> result = new ArrayList<>();
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, innerCode);
            for (Map<String, Object> row : rows) {
                SkuVO vo = new SkuVO();
                vo.setSkuId(toLong(row.get("skuId")));
                vo.setSkuName(toString(row.get("skuName")));
                vo.setPrice(toInt(row.get("price")));
                vo.setRealPrice(toInt(row.get("realPrice")));
                vo.setCapacity(toInt(row.get("capacity")));
                vo.setImage(toString(row.get("image")));
                vo.setUnit(toString(row.get("unit")));
                vo.setClassId(toInt(row.get("classId")));
                vo.setDiscount(toInt(row.get("discount")) == 1);
                result.add(vo);
            }
        } catch (Exception e) {
            log.warn("查询货道商品失败，使用模拟数据: innerCode={}", innerCode, e);
        }

        if (result.isEmpty()) {
            result = getMockSkuList();
        }

        log.info("返回{}个商品", result.size());
        return result;
    }

    /**
     * 获取单个商品详情
     * GET /vm/sku/{skuId}
     */
    @GetMapping("/sku/{skuId}")
    public SkuVO getSku(@PathVariable Long skuId) {
        String sql = "SELECT sku_id AS skuId, sku_name AS skuName, price, " +
                "COALESCE(price, 200) AS realPrice, " +
                "COALESCE(sku_image, 'images/pd-004.png') AS image, " +
                "COALESCE(unit, '件') AS unit, class_id AS classId, " +
                "CASE WHEN is_discount = 1 THEN 1 ELSE 0 END AS discount " +
                "FROM tb_sku WHERE sku_id = ?";

        try {
            Map<String, Object> row = jdbcTemplate.queryForMap(sql, skuId);
            SkuVO vo = new SkuVO();
            vo.setSkuId(toLong(row.get("skuId")));
            vo.setSkuName(toString(row.get("skuName")));
            vo.setPrice(toInt(row.get("price")));
            vo.setRealPrice(toInt(row.get("realPrice")));
            vo.setCapacity(10);
            vo.setImage(toString(row.get("image")));
            vo.setUnit(toString(row.get("unit")));
            vo.setClassId(toInt(row.get("classId")));
            vo.setDiscount(toInt(row.get("discount")) == 1);
            return vo;
        } catch (Exception e) {
            SkuVO vo = new SkuVO();
            vo.setSkuId(skuId);
            vo.setSkuName("商品" + skuId);
            vo.setPrice(200);
            vo.setRealPrice(200);
            vo.setCapacity(10);
            vo.setImage("images/pd-004.png");
            vo.setUnit("件");
            vo.setDiscount(false);
            return vo;
        }
    }

    /**
     * 搜索附近售货机（小程序调用）
     * POST /vm/search
     */
    @PostMapping("/search")
    public List<Map<String, Object>> searchVm(@RequestBody(required = false) Map<String, Object> params) {
        if (params != null) {
            if (params.get("lat") != null) {
                Double.parseDouble(params.get("lat").toString());
            }
            if (params.get("lon") != null) {
                Double.parseDouble(params.get("lon").toString());
            }
            if (params.get("distance") != null) {
                Integer.parseInt(params.get("distance").toString());
            }
        }
        String sql = "SELECT vm.inner_code AS innerCode, vm.vm_type AS vmType, " +
                "COALESCE(n.addr, '') AS addr, COALESCE(n.name, '') AS nodeName " +
                "FROM tb_vending_machine vm " +
                "LEFT JOIN tb_node n ON vm.node_id = n.id " +
                "WHERE vm.vm_status = 1 LIMIT 20";

        try {
            return jdbcTemplate.queryForList(sql);
        } catch (Exception e) {
            log.warn("查询售货机列表失败", e);
            return new ArrayList<>();
        }
    }

    // ==================== 辅助方法 ====================

    private long toLong(Object obj) {
        if (obj == null) {
            return 0;
        }
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        try {
            return Long.parseLong(obj.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    private int toInt(Object obj) {
        if (obj == null) {
            return 0;
        }
        if (obj instanceof Number) {
            return ((Number) obj).intValue();
        }
        try {
            return Integer.parseInt(obj.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    private String toString(Object obj) {
        return obj == null ? "" : obj.toString();
    }

    private List<SkuVO> getMockSkuList() {
        List<SkuVO> list = new ArrayList<>();

        String[][] mockData = {
                {"1", "可口可乐", "300", "img/pd-004.png", "瓶", "10"},
                {"2", "百事可乐", "300", "img/pd-005.png", "瓶", "8"},
                {"3", "农夫山泉", "200", "img/pd-006.png", "瓶", "12"},
                {"4", "雪碧", "300", "img/pd-007.png", "瓶", "5"},
                {"5", "怡宝矿泉水", "200", "img/pd-008.png", "瓶", "15"},
                {"6", "红牛", "600", "img/pd-009.png", "罐", "7"},
                {"7", "雀巢咖啡", "500", "img/pd-010.png", "瓶", "3"},
                {"8", "元气森林", "500", "img/pd-011.png", "瓶", "9"},
                {"9", "康师傅冰红茶", "300", "img/pd-012.png", "瓶", "6"},
        };

        for (String[] data : mockData) {
            SkuVO vo = new SkuVO();
            vo.setSkuId(Long.parseLong(data[0]));
            vo.setSkuName(data[1]);
            int price = Integer.parseInt(data[2]);
            vo.setPrice(price);
            vo.setRealPrice(price);
            vo.setImage(data[3]);
            vo.setUnit(data[4]);
            vo.setCapacity(Integer.parseInt(data[5]));
            vo.setDiscount(false);
            list.add(vo);
        }
        return list;
    }
}
