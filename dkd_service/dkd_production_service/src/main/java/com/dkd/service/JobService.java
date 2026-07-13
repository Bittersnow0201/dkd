package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.JobEntity;

public interface JobService extends IService<JobEntity> {

    /**
     * 获取自动补货阈值
     */
    Integer getAlertValue();

    /**
     * 设置自动补货阈值
     */
    boolean updateAlertValue(Integer alertValue);
}
