package com.dkd.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dkd.entity.TaskEntity;
import com.dkd.entity.TaskTypeEntity;
import com.dkd.http.request.CreateTaskReq;
import com.dkd.http.request.TaskSearchRequest;
import com.dkd.http.request.UserWorkReq;
import com.dkd.vo.CollectReportVO;
import com.dkd.vo.Pager;
import com.dkd.vo.RankVO;
import com.dkd.vo.TaskReportInfoVO;
import com.dkd.vo.TaskVO;
import com.dkd.vo.UserWorkTop10VO;
import com.dkd.vo.UserWorkVO;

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

    /**
     * 获取工单汇总信息（人员统计头部信息）
     * @param start 开始时间
     * @param end 结束时间
     * @return
     */
    List<TaskReportInfoVO> getTaskReportInfo(String start, String end);

    /**
     * 获取工单状态统计
     * @param start 开始日期
     * @param end 结束日期
     * @return
     */
    List<CollectReportVO> getCollectReport(String start, String end);

    /**
     * 获取人员排名Top10
     * @param start 开始日期
     * @param end 结束日期
     * @param isRepair 是否是运维工单
     * @param regionId 区域Id
     * @return
     */
    List<UserWorkTop10VO> getUserWorkTop10(String start, String end, Boolean isRepair, Long regionId);

    /**
     * 获取用户工作量
     * @param req
     * @return
     */
    UserWorkVO getUserWork(UserWorkReq req);

    //update-begin---author:admin ---date:20260715  for：【帝可得】设备详情-补货/维修次数-----------
    /**
     * 设备补货次数
     */
    Integer supplyCount(String innerCode, String start, String end);

    /**
     * 设备维修次数
     */
    Integer repairCount(String innerCode, String start, String end);
    //update-end---author:admin ---date:20260715  for：【帝可得】设备详情-补货/维修次数-----------
}