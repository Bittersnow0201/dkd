package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.TaskEntity;
import com.dkd.entity.TaskTypeEntity;
import com.dkd.http.request.CreateTaskReq;
import com.dkd.http.request.TaskSearchRequest;
import com.dkd.vo.Pager;
import com.dkd.vo.RankVO;
import com.dkd.vo.TaskVO;

import java.util.List;

public interface TaskService extends IService<TaskEntity> {

    /**
     * 创建工单
     * @param req
     * @return
     */
    Boolean createTask(CreateTaskReq req);

    /**
     * 搜索工单
     * @param req
     * @return
     */
    Pager<TaskVO> search(TaskSearchRequest req);

    boolean cancel(String taskId);

    /**
     * 获取工单详情
     * @param taskId
     * @return
     */
    TaskVO taskInfo(Long taskId);

    /**
     * 获取工单类型列表
     * @return
     */
    List<TaskTypeEntity> getTaskTypeList();

    boolean accept(String taskId);

    boolean complete(String taskId);

    RankVO rank(Integer userId);
}
