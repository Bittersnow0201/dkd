package com.dkd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.TaskStatus;
import com.dkd.config.constant.TaskType;
import com.dkd.dao.TaskDao;
import com.dkd.dao.TaskDetailDao;
import com.dkd.dao.TaskTypeDao;
import com.dkd.entity.TaskDetailEntity;
import com.dkd.entity.TaskEntity;
import com.dkd.entity.TaskTypeEntity;
import com.dkd.feign.UserService;
import com.dkd.feign.dto.UserResp;
import com.dkd.http.request.CreateTaskReq;
import com.dkd.http.request.TaskDetailReq;
import com.dkd.http.request.TaskSearchRequest;
import com.dkd.http.request.UserWorkReq;
import com.dkd.service.TaskService;
import com.dkd.vo.CollectReportVO;
import com.dkd.vo.Pager;
import com.dkd.vo.TaskReportInfoVO;
import com.dkd.vo.TaskTypeVO;
import com.dkd.vo.TaskVO;
import com.dkd.vo.UserWorkTop10VO;
import com.dkd.vo.UserWorkVO;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl extends ServiceImpl<TaskDao, TaskEntity> implements TaskService {

    private final TaskDao taskDao;

    private final TaskDetailDao taskDetailDao;

    private final TaskTypeDao taskTypeDao;

    private final UserService userService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createTask(CreateTaskReq req) {
        String userName = null;
        Long regionId = null;
        // 通过Feign调用user-service获取用户信息（仅当userId不为null时）
        if (req.getUserId() != null) {
            try {
                UserResp userResp = userService.getUserById(req.getUserId());
                if (userResp != null) {
                    userName = userResp.getUserName();
                    regionId = userResp.getRegionId();
                }
            } catch (Exception e) {
                log.warn("调用user-service获取用户信息失败, userId: {}", req.getUserId(), e);
            }
        }

        // 创建工单
        TaskEntity task = new TaskEntity();
        task.setTaskCode(generateTaskCode());
        task.setTaskStatus(TaskStatus.TASK_STATUS_CREATE);
        task.setCreateType(req.getCreateType());
        task.setInnerCode(req.getInnerCode());
        task.setUserId(req.getUserId());
        task.setUserName(userName);
        task.setRegionId(regionId);
        task.setDesc(req.getDesc());
        task.setProductTypeId(req.getProductType());

        taskDao.insert(task);

        // 补货工单才需要保存补货明细
        if (TaskType.TASK_TYPE_SUPPLY.equals(req.getProductType()) && req.getDetails() != null) {
            for (TaskDetailReq detailReq : req.getDetails()) {
                TaskDetailEntity detail = new TaskDetailEntity();
                detail.setTaskId(task.getTaskId());
                detail.setChannelCode(detailReq.getChannelCode());
                detail.setExpectCapacity(detailReq.getExpectCapacity());
                detail.setSkuId(detailReq.getSkuId() != null ? Long.valueOf(detailReq.getSkuId()) : null);
                detail.setSkuName(detailReq.getSkuName());
                detail.setSkuImage(detailReq.getSkuImage());
                taskDetailDao.insert(detail);
            }
        }

        return true;
    }

    @Override
    public Pager<TaskVO> search(TaskSearchRequest req) {
        // 构建查询条件
        LambdaQueryWrapper<TaskEntity> wrapper = Wrappers.lambdaQuery();
        if (!Strings.isNullOrEmpty(req.getInnerCode())) {
            wrapper.eq(TaskEntity::getInnerCode, req.getInnerCode());
        }
        if (req.getUserId() != null) {
            wrapper.eq(TaskEntity::getUserId, req.getUserId());
        }
        if (!Strings.isNullOrEmpty(req.getTaskCode())) {
            wrapper.eq(TaskEntity::getTaskCode, req.getTaskCode());
        }
        if (req.getStatus() != null) {
            wrapper.eq(TaskEntity::getTaskStatus, req.getStatus());
        }
        if (req.getIsRepair() != null && req.getIsRepair()) {
            wrapper.eq(TaskEntity::getProductTypeId, TaskType.TASK_TYPE_REPAIR);
        }
        if (!Strings.isNullOrEmpty(req.getStart())) {
            LocalDate startDate = LocalDate.parse(req.getStart(), DateTimeFormatter.ISO_LOCAL_DATE);
            wrapper.ge(TaskEntity::getCreateTime, startDate.atStartOfDay());
        }
        if (!Strings.isNullOrEmpty(req.getEnd())) {
            LocalDate endDate = LocalDate.parse(req.getEnd(), DateTimeFormatter.ISO_LOCAL_DATE);
            wrapper.le(TaskEntity::getCreateTime, endDate.atTime(LocalTime.MAX));
        }
        wrapper.orderByDesc(TaskEntity::getCreateTime);

        // 分页查询
        int pageIndex = req.getPageIndex() != null ? req.getPageIndex() : 1;
        int pageSize = req.getPageSize() != null ? req.getPageSize() : 10;
        Page<TaskEntity> page = taskDao.selectPage(new Page<>(pageIndex, pageSize), wrapper);

        // 查询工单类型信息并转换
        List<TaskTypeEntity> typeList = taskTypeDao.selectList(null);
        Map<Integer, TaskTypeEntity> typeMap = typeList.stream()
                .collect(Collectors.toMap(TaskTypeEntity::getTypeId, t -> t));

        List<TaskVO> voList = page.getRecords().stream().map(task -> {
            TaskVO vo = new TaskVO();
            vo.setTaskId(task.getTaskId());
            vo.setTaskCode(task.getTaskCode());
            vo.setTaskStatus(task.getTaskStatus());
            vo.setInnerCode(task.getInnerCode());
            vo.setCreateType(task.getCreateType());
            vo.setAddr(task.getAddr());
            vo.setAssignorId(task.getAssignorId());
            vo.setUserName(task.getUserName());
            vo.setDesc(task.getDesc());
            vo.setRegionId(task.getRegionId());
            vo.setCreateTime(task.getCreateTime());
            vo.setUpdateTime(task.getUpdateTime());

            // 设置工单类型信息
            TaskTypeEntity typeEntity = typeMap.get(task.getProductTypeId());
            if (typeEntity != null) {
                TaskTypeVO typeVO = new TaskTypeVO();
                typeVO.setTypeId(typeEntity.getTypeId());
                typeVO.setTypeName(typeEntity.getTypeName());
                typeVO.setType(typeEntity.getType());
                vo.setTaskType(typeVO);
            }

            return vo;
        }).collect(Collectors.toList());

        // 构建分页结果
        Pager<TaskVO> pager = new Pager<>();
        pager.setPageIndex(page.getCurrent());
        pager.setPageSize(page.getSize());
        pager.setTotalCount(page.getTotal());
        pager.setCurrentPageRecords(voList);
        return pager;
    }

    @Override
    public boolean cancel(String taskId) {
        TaskEntity task = getById(taskId);

        task.setTaskStatus(TaskStatus.TASK_STATUS_CANCEL);
        return updateById(task);
    }



    @Override
    public TaskVO taskInfo(Long taskId) {
        TaskEntity task = getById(taskId);
        if (task == null) {
            return null;
        }
        TaskVO vo = new TaskVO();
        vo.setTaskId(task.getTaskId());
        vo.setTaskCode(task.getTaskCode());
        vo.setTaskStatus(task.getTaskStatus());
        vo.setInnerCode(task.getInnerCode());
        vo.setCreateType(task.getCreateType());
        vo.setAddr(task.getAddr());
        vo.setAssignorId(task.getAssignorId());
        vo.setUserName(task.getUserName());
        vo.setDesc(task.getDesc());
        vo.setRegionId(task.getRegionId());
        vo.setCreateTime(task.getCreateTime());
        vo.setUpdateTime(task.getUpdateTime());

        // 设置工单类型信息
        TaskTypeEntity typeEntity = taskTypeDao.selectById(task.getProductTypeId());
        if (typeEntity != null) {
            TaskTypeVO typeVO = new TaskTypeVO();
            typeVO.setTypeId(typeEntity.getTypeId());
            typeVO.setTypeName(typeEntity.getTypeName());
            typeVO.setType(typeEntity.getType());
            vo.setTaskType(typeVO);
        }

        return vo;
    }

    @Override
    public List<TaskTypeEntity> getTaskTypeList() {
        return taskTypeDao.selectList(null);
    }

    @Override
    public List<TaskReportInfoVO> getTaskReportInfo(String start, String end) {
        // 解析时间范围
        LocalDateTime startTime = LocalDateTime.parse(start, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        LocalDateTime endTime = LocalDateTime.parse(end, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        // 查询指定时间范围内的工单
        LambdaQueryWrapper<TaskEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.ge(TaskEntity::getCreateTime, startTime);
        wrapper.le(TaskEntity::getCreateTime, endTime);
        List<TaskEntity> taskList = taskDao.selectList(wrapper);

        int total = taskList.size();
        long completedTotal = taskList.stream().filter(t -> TaskStatus.TASK_STATUS_FINISH.equals(t.getTaskStatus())).count();
        long cancelTotal = taskList.stream().filter(t -> TaskStatus.TASK_STATUS_CANCEL.equals(t.getTaskStatus())).count();
        long progressTotal = taskList.stream().filter(t -> !TaskStatus.TASK_STATUS_FINISH.equals(t.getTaskStatus())
                && !TaskStatus.TASK_STATUS_CANCEL.equals(t.getTaskStatus())).count();
        long workerCount = taskList.stream().map(TaskEntity::getUserId).distinct().filter(java.util.Objects::nonNull).count();

        // 分别统计运维和运营
        List<TaskReportInfoVO> result = new ArrayList<>();

        TaskReportInfoVO repairVO = new TaskReportInfoVO();
        repairVO.setRepair(true);
        repairVO.setDate(start.split(" ")[0]);
        repairVO.setTotal((int) taskList.stream().filter(t -> TaskType.TASK_TYPE_REPAIR.equals(t.getProductTypeId())).count());
        repairVO.setCompletedTotal(0);
        repairVO.setCancelTotal(0);
        repairVO.setProgressTotal(0);
        repairVO.setWorkerCount(0);

        TaskReportInfoVO operationVO = new TaskReportInfoVO();
        operationVO.setRepair(false);
        operationVO.setDate(start.split(" ")[0]);
        operationVO.setTotal(total);
        operationVO.setCompletedTotal((int) completedTotal);
        operationVO.setCancelTotal((int) cancelTotal);
        operationVO.setProgressTotal((int) progressTotal);
        operationVO.setWorkerCount((int) workerCount);

        result.add(repairVO);
        result.add(operationVO);
        return result;
    }

    @Override
    public List<CollectReportVO> getCollectReport(String start, String end) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ISO_LOCAL_DATE);

        List<CollectReportVO> result = new ArrayList<>();
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            LocalDateTime dayStart = currentDate.atStartOfDay();
            LocalDateTime dayEnd = currentDate.atTime(LocalTime.MAX);

            LambdaQueryWrapper<TaskEntity> wrapper = Wrappers.lambdaQuery();
            wrapper.ge(TaskEntity::getCreateTime, dayStart);
            wrapper.le(TaskEntity::getCreateTime, dayEnd);
            List<TaskEntity> dayTasks = taskDao.selectList(wrapper);

            CollectReportVO vo = new CollectReportVO();
            vo.setCollectDate(currentDate.format(DateTimeFormatter.ISO_LOCAL_DATE));
            vo.setFinishCount((int) dayTasks.stream().filter(t -> TaskStatus.TASK_STATUS_FINISH.equals(t.getTaskStatus())).count());
            vo.setProgressCount((int) dayTasks.stream().filter(t -> !TaskStatus.TASK_STATUS_FINISH.equals(t.getTaskStatus())
                    && !TaskStatus.TASK_STATUS_CANCEL.equals(t.getTaskStatus())).count());
            vo.setCancelCount((int) dayTasks.stream().filter(t -> TaskStatus.TASK_STATUS_CANCEL.equals(t.getTaskStatus())).count());
            result.add(vo);

            currentDate = currentDate.plusDays(1);
        }
        return result;
    }

    @Override
    public List<UserWorkTop10VO> getUserWorkTop10(String start, String end, Boolean isRepair, Long regionId) {
        LocalDate startDate = LocalDate.parse(start, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDate endDate = LocalDate.parse(end, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

        LambdaQueryWrapper<TaskEntity> wrapper = Wrappers.lambdaQuery();
        wrapper.ge(TaskEntity::getCreateTime, startTime);
        wrapper.le(TaskEntity::getCreateTime, endTime);
        wrapper.eq(TaskEntity::getTaskStatus, TaskStatus.TASK_STATUS_FINISH);
        if (isRepair != null && isRepair) {
            wrapper.eq(TaskEntity::getProductTypeId, TaskType.TASK_TYPE_REPAIR);
        }
        if (regionId != null && regionId > 0) {
            wrapper.eq(TaskEntity::getRegionId, regionId);
        }
        wrapper.isNotNull(TaskEntity::getUserId);

        List<TaskEntity> taskList = taskDao.selectList(wrapper);

        // 按用户分组统计
        Map<Integer, List<TaskEntity>> userGroup = taskList.stream()
                .collect(Collectors.groupingBy(TaskEntity::getUserId));

        List<UserWorkTop10VO> result = userGroup.entrySet().stream()
                .map(entry -> {
                    UserWorkTop10VO vo = new UserWorkTop10VO();
                    vo.setUserName(entry.getValue().get(0).getUserName());
                    vo.setWorkCount(entry.getValue().size());
                    return vo;
                })
                .sorted((a, b) -> b.getWorkCount().compareTo(a.getWorkCount()))
                .limit(10)
                .collect(Collectors.toList());

        return result;
    }

    @Override
    public UserWorkVO getUserWork(UserWorkReq req) {
        LambdaQueryWrapper<TaskEntity> wrapper = Wrappers.lambdaQuery();
        if (req.getUserId() != null) {
            wrapper.eq(TaskEntity::getUserId, req.getUserId());
        }
        if (!Strings.isNullOrEmpty(req.getStart())) {
            LocalDateTime startTime = LocalDateTime.parse(req.getStart(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.ge(TaskEntity::getCreateTime, startTime);
        }
        if (!Strings.isNullOrEmpty(req.getEnd())) {
            LocalDateTime endTime = LocalDateTime.parse(req.getEnd(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            wrapper.le(TaskEntity::getCreateTime, endTime);
        }

        List<TaskEntity> taskList = taskDao.selectList(wrapper);

        UserWorkVO vo = new UserWorkVO();
        vo.setUserId(req.getUserId());
        vo.setTotal(taskList.size());
        vo.setWorkCount((int) taskList.stream().filter(t -> TaskStatus.TASK_STATUS_FINISH.equals(t.getTaskStatus())).count());
        vo.setProgressTotal((int) taskList.stream().filter(t -> !TaskStatus.TASK_STATUS_FINISH.equals(t.getTaskStatus())
                && !TaskStatus.TASK_STATUS_CANCEL.equals(t.getTaskStatus())).count());
        vo.setCancelCount((int) taskList.stream().filter(t -> TaskStatus.TASK_STATUS_CANCEL.equals(t.getTaskStatus())).count());
        return vo;
    }

    /**
     * 生成工单编号: TK + yyyyMMddHHmmss + 4位随机数
     */
    private String generateTaskCode() {
        LocalDateTime now = LocalDateTime.now();
        String datePart = now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomPart = String.format("%04d", new Random().nextInt(10000));
        return "TK" + datePart + randomPart;
    }
}
