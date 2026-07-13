package com.dkd.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.dao.JobDao;
import com.dkd.entity.JobEntity;
import com.dkd.service.JobService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobServiceImpl extends ServiceImpl<JobDao, JobEntity> implements JobService {

    @Override
    public Integer getAlertValue() {
        List<JobEntity> list = list();
        if (list.isEmpty()) {
            return 0;
        }
        return list.get(0).getAlertValue();
    }

    @Override
    public boolean updateAlertValue(Integer alertValue) {
        List<JobEntity> list = list();
        if (list.isEmpty()) {
            JobEntity job = new JobEntity();
            job.setAlertValue(alertValue);
            return save(job);
        }
        JobEntity job = list.get(0);
        job.setAlertValue(alertValue);
        return updateById(job);
    }
}
