package com.dkd.job;

import com.dkd.config.constant.TaskType;
import com.dkd.feign.VmService;
import com.dkd.http.request.CreateTaskReq;
import com.dkd.service.JobService;
import com.dkd.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * 自动补货工单定时任务
 * 定时检查运营中的售货机，根据补货阈值和上次补货时间自动创建补货工单
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AutoSupplyJob {

    private final TaskService taskService;
    private final JobService jobService;
    private final VmService vmService;

    /**
     * 每5分钟执行一次自动补货检查
     */
    @Scheduled(cron = "0 */5 * * * ?")
    public void checkAndCreateSupplyTask() {
        log.info("========== 自动补货工单检查开始 ==========");

        try {
            // 1. 获取补货阈值
            Integer alertValue = jobService.getAlertValue();
            if (alertValue == null || alertValue <= 0) {
                log.info("补货阈值未设置或为0，跳过自动补货检查");
                return;
            }
            log.info("当前补货阈值: {}%", alertValue);

            // 2. 查询运营中的售货机
            List<Map<String, Object>> operatingVms;
            try {
                operatingVms = vmService.getOperatingVms();
            } catch (Exception e) {
                log.error("调用vm-service获取运营中设备失败", e);
                return;
            }

            if (operatingVms == null || operatingVms.isEmpty()) {
                log.info("没有运营中的售货机");
                return;
            }
            log.info("运营中售货机数量: {}", operatingVms.size());

            // 阈值映射：10%→72h, 50%→24h, 90%→6h
            long thresholdHours = getThresholdHours(alertValue);

            // 3. 遍历检查每台设备
            int createdCount = 0;
            for (Map<String, Object> vm : operatingVms) {
                String innerCode = (String) vm.get("innerCode");
                if (innerCode == null || innerCode.isEmpty()) {
                    log.warn("跳过innerCode为空的设备记录");
                    continue;
                }

                if (needSupply(vm, thresholdHours)) {
                    try {
                        CreateTaskReq req = new CreateTaskReq();
                        req.setCreateType(1); // 1=自动创建
                        req.setInnerCode(innerCode);
                        req.setProductType(TaskType.TASK_TYPE_SUPPLY);
                        req.setDesc("自动补货工单 - 阈值" + alertValue + "%");

                        taskService.createTask(req);
                        createdCount++;
                        log.info("自动创建补货工单成功 - 设备: {}", innerCode);
                    } catch (Exception e) {
                        log.error("自动创建补货工单异常 - 设备: {}", innerCode, e);
                    }
                }
            }

            log.info("自动补货工单检查完成 - 本次创建: {}, 检查总数: {}", createdCount, operatingVms.size());
        } catch (Exception e) {
            log.error("自动补货工单检查异常", e);
        }

        log.info("========== 自动补货工单检查结束 ==========");
    }

    /**
     * 根据补货阈值映射为小时数
     * 10% → 72h, 50% → 24h, 90% → 6h
     */
    private long getThresholdHours(int alertValue) {
        if (alertValue <= 10) {
            return 72;
        } else if (alertValue <= 30) {
            return 48;
        } else if (alertValue <= 50) {
            return 24;
        } else if (alertValue <= 70) {
            return 12;
        }
        return 6;
    }

    /**
     * 判断设备是否需要补货
     */
    private boolean needSupply(Map<String, Object> vm, long thresholdHours) {
        String innerCode = (String) vm.get("innerCode");
        Object lastSupplyTimeObj = vm.get("lastSupplyTime");

        // 从未补货，需要创建工单
        if (lastSupplyTimeObj == null) {
            log.info("设备 {} 从未补货，触发自动工单", innerCode);
            return true;
        }

        // 解析补货时间
        LocalDateTime lastSupplyTime = parseDateTime(lastSupplyTimeObj);
        if (lastSupplyTime == null) {
            log.warn("无法解析设备 {} 的补货时间: {}", innerCode, lastSupplyTimeObj);
            return false;
        }

        // 计算距离上次补货的小时数
        long hoursSince = ChronoUnit.HOURS.between(lastSupplyTime, LocalDateTime.now());
        return hoursSince >= thresholdHours;
    }

    /**
     * 尝试多种格式解析日期时间，支持 LocalDateTime / Timestamp / Date
     */
    private LocalDateTime parseDateTime(Object obj) {
        if (obj instanceof LocalDateTime) {
            return (LocalDateTime) obj;
        }
        if (obj instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) obj).toLocalDateTime();
        }
        if (obj instanceof java.util.Date) {
            return ((java.util.Date) obj).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
        }
        String str = obj.toString().replace("T", " ");
        DateTimeFormatter[] formats = {
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS"),
                DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        };
        for (DateTimeFormatter fmt : formats) {
            try {
                return LocalDateTime.parse(str, fmt);
            } catch (Exception ignored) {
            }
        }
        return null;
    }
}
