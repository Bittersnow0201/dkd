package com.dkd.service.impl;

import cn.elegent.token.dto.RefreshDTO;
import cn.elegent.token.refresh.service.TokenService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.LoginType;
import com.dkd.dao.UserDao;
import com.dkd.dao.RoleDao;
import com.dkd.entity.RoleEntity;
import com.dkd.entity.UserEntity;
import com.dkd.http.dto.UserDTO;
import com.dkd.http.request.AppUpdatePwdReq;
import com.dkd.http.request.LoginReq;
import com.dkd.http.request.UserReq;
import com.dkd.http.response.UserResp;
import com.dkd.http.response.AppUserProfileResp;
import com.dkd.http.response.LoginResp;
import com.dkd.service.PartnerService;
import com.dkd.service.UserService;
import com.dkd.sms.SmsSender;
import com.dkd.utils.BCrypt;
import com.dkd.vo.OperatorRespVO;
import com.dkd.vo.Pager;
import com.dkd.vo.UserWorkVO;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author Administrator
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserDao, UserEntity> implements UserService {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PartnerService partnerService;

    @Autowired
    private SmsSender smsSender;

    @Autowired
    private RoleDao roleDao;

    @Override
    public LoginResp login(LoginReq req) throws IOException {
        if (req.getLoginType().equals(LoginType.LOGIN_ADMIN.getCode())) {
            return this.adminLogin(req);
        } else if (req.getLoginType().equals(LoginType.LOGIN_EMP.getCode())) {
            //运营人员登录  手机端
            return this.empLogin(req);
        } else if (req.getLoginType().equals(LoginType.LOGIN_PARTNER.getCode())) {
            //合作商登录
            return partnerService.login(req);
        }

        LoginResp resp = new LoginResp();
        resp.setSuccess(false);
        resp.setMsg("不存在该账户");

        return resp;
    }

    @Override
    public AppUserProfileResp getUserProfile(Integer userId) {
        UserEntity entity = this.getById(userId);
        if (entity == null) {
            return null;
        }
        AppUserProfileResp resp = new AppUserProfileResp();
        BeanUtils.copyProperties(entity, resp);
        return resp;
    }

    @Override
    public boolean updatePassword(AppUpdatePwdReq req) {
        // 校验短信验证码
        String code = redisTemplate.opsForValue().get(req.getMobile());
        if (Strings.isNullOrEmpty(code) || !code.equals(req.getCode())) {
            return false;
        }
        // 根据手机号查询用户
        UserEntity userEntity = this.getOne(Wrappers.<UserEntity>lambdaQuery().eq(UserEntity::getMobile, req.getMobile()));
        if (userEntity == null) {
            return false;
        }
        // BCrypt加密新密码并更新
        String newPwd = BCrypt.hashpw(req.getNewPassword(), BCrypt.gensalt());
        userEntity.setPassword(newPwd);
        return this.updateById(userEntity);
    }

    @Override
    public void sendCode(String mobile) {
        //非空校验
        if (Strings.isNullOrEmpty(mobile)) {
            return;
        }
        //查询用户表中是否存在该手机号
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserEntity::getMobile, mobile);
        if (this.count(wrapper) <= 0) {
            return;  //如果不存在，直接返回
        }
        if (redisTemplate.opsForValue().get(mobile) != null) {
            return;  //避免5分钟内重复发送
        }
        //生成5位短信验证码
        StringBuilder sbCode = new StringBuilder();
        Stream.generate(() -> new Random().nextInt(10))
                .limit(5)
                .forEach(x -> sbCode.append(x));
        //将验证码放入redis  ，5分钟过期  Key  : 前缀(LOGIN_CODE_)+手机号
        redisTemplate.opsForValue().set(mobile, sbCode.toString(), Duration.ofMinutes(5));
        log.info("短信验证码：" + sbCode.toString());
        //发送短信
        //smsSender.sendMsg(mobile, sbCode.toString());
    }

    @Override
    public Pager<UserWorkVO> searchUserWork(Long pageIndex, Long pageSize, String userName, Integer roleId, Boolean isRepair) {
        Page<UserEntity> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<UserEntity> wrapper = Wrappers.lambdaQuery();
        if (!Strings.isNullOrEmpty(userName)) {
            wrapper.like(UserEntity::getUserName, userName);
        }
        if (roleId != null) {
            wrapper.eq(UserEntity::getRoleId, roleId);
        }
        this.page(page, wrapper);

        List<UserWorkVO> voList = page.getRecords().stream().map(user -> {
            UserWorkVO vo = new UserWorkVO();
            vo.setUserId(user.getId());
            vo.setUserName(user.getUserName());
            vo.setMobile(user.getMobile());
            vo.setRoleName(user.getRoleCode());
            vo.setWorkCount(0);
            vo.setProgressTotal(0);
            vo.setCancelCount(0);
            vo.setTotal(0);
            return vo;
        }).collect(Collectors.toList());

        Pager<UserWorkVO> pager = new Pager<>();
        pager.setPageIndex(page.getCurrent());
        pager.setPageSize(page.getSize());
        pager.setTotalCount(page.getTotal());
        pager.setCurrentPageRecords(voList);
        return pager;
    }

    @Override
    public List<OperatorRespVO> getOperatorList(String innerCode) {
        // 查询所有运营人员（根据角色编码过滤，实际使用时可调整）
        List<UserEntity> users = this.list(Wrappers.<UserEntity>lambdaQuery()
                .isNotNull(UserEntity::getUserName));
        return users.stream().map(user -> {
            OperatorRespVO vo = new OperatorRespVO();
            vo.setUserId(user.getId());
            vo.setUserName(user.getUserName());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<OperatorRespVO> getRepairerList(String innerCode) {
        // 查询所有维修人员（根据角色编码过滤，实际使用时可调整）
        List<UserEntity> users = this.list(Wrappers.<UserEntity>lambdaQuery()
                .isNotNull(UserEntity::getUserName));
        return users.stream().map(user -> {
            OperatorRespVO vo = new OperatorRespVO();
            vo.setUserId(user.getId());
            vo.setUserName(user.getUserName());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Pager<UserEntity> findPage(long pageIndex, long pageSize, String userName, Integer roleId, Boolean isRepair) {
        Page<UserEntity> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<UserEntity> wrapper = Wrappers.lambdaQuery();
        if (!Strings.isNullOrEmpty(userName)) {
            wrapper.like(UserEntity::getUserName, userName);
        }
        if (roleId != null) {
            wrapper.eq(UserEntity::getRoleId, roleId);
        }
        this.page(page, wrapper);
        // 关联角色信息
        for (UserEntity user : page.getRecords()) {
            if (user.getRoleId() != null) {
                RoleEntity role = roleDao.selectById(user.getRoleId());
                user.setRole(role);
            }
        }
        Pager<UserEntity> pager = new Pager<>();
        pager.setPageIndex(page.getCurrent());
        pager.setPageSize(page.getSize());
        pager.setTotalCount(page.getTotal());
        pager.setCurrentPageRecords(page.getRecords());
        return pager;
    }

    @Override
    public UserResp getUserInfo(Integer id) {
        UserEntity entity = this.getById(id);
        if (entity == null) {
            return null;
        }
        UserResp resp = new UserResp();
        BeanUtils.copyProperties(entity, resp);
        resp.setUserId(entity.getId());
        // 关联角色名称
        if (entity.getRoleId() != null) {
            RoleEntity role = roleDao.selectById(entity.getRoleId());
            if (role != null) {
                resp.setRoleName(role.getRoleName());
            }
        }
        return resp;
    }

    @Override
    public boolean addUser(UserReq req) {
        UserEntity entity = new UserEntity();
        BeanUtils.copyProperties(req, entity);
        // 设置默认密码123456，BCrypt加密
        entity.setPassword(BCrypt.hashpw("123456", BCrypt.gensalt()));
        return this.save(entity);
    }

    @Override
    public boolean updateUser(Integer id, UserReq req) {
        UserEntity entity = this.getById(id);
        if (entity == null) {
            return false;
        }
        BeanUtils.copyProperties(req, entity);
        entity.setId(id);
        return this.updateById(entity);
    }


    /**
     * 运维运营人员登录
     *
     * @param req
     * @return
     * @throws IOException
     */
    private LoginResp empLogin(LoginReq req) throws IOException {
        LoginResp resp = new LoginResp();
        resp.setSuccess(false);
        String code = redisTemplate.boundValueOps(req.getMobile()).get();
        if (Strings.isNullOrEmpty(code)) {
            resp.setMsg("验证码错误");
            return resp;
        }
        if (!req.getCode().equals(code)) {
            resp.setMsg("验证码错误");
            return resp;
        }
        UserEntity userEntity = this.getOne(Wrappers.<UserEntity>lambdaQuery().eq(UserEntity::getMobile, req.getMobile()));
        if (userEntity == null) {
            resp.setMsg("不存在该账户");
            return resp;
        }
        return okResp(userEntity, LoginType.LOGIN_EMP);
    }

    /**
     * 管理员登录
     *
     * @param req
     * @return
     * @throws IOException
     */
    private LoginResp adminLogin(LoginReq req) throws IOException {
        LoginResp resp = new LoginResp();
        resp.setSuccess(false);
        //从Redis中获取图片验证码字符串 生成验证码的时候存入
        String code = redisTemplate.boundValueOps(req.getClientToken()).get();
        if (Strings.isNullOrEmpty(code)) {
            resp.setMsg("验证码错误");
            return resp;
        }
        if (!req.getCode().equals(code)) {
            resp.setMsg("验证码错误");
            return resp;
        }
        UserEntity userEntity = this.getOne(Wrappers.<UserEntity>lambdaQuery().eq(UserEntity::getLoginName, req.getLoginName()));
        if (userEntity == null) {
            resp.setMsg("账户名或密码错误");
            return resp;
        }
        boolean loginSuccess = BCrypt.checkpw(req.getPassword(), userEntity.getPassword());
        if (!loginSuccess) {
            resp.setMsg("账户名或密码错误");
            return resp;
        }
        return okResp(userEntity, LoginType.LOGIN_ADMIN);
    }


    /**
     * 登录成功签发token
     *
     * @param userEntity
     * @param loginType
     * @return
     */
    private LoginResp okResp(UserEntity userEntity, LoginType loginType) throws IOException {
        LoginResp resp = new LoginResp();
        resp.setSuccess(true);
        resp.setRoleCode(userEntity.getRoleCode());
        resp.setUserName(userEntity.getUserName());
        resp.setUserId(userEntity.getId());
        resp.setRegionId(userEntity.getRegionId() + "");
        resp.setMsg("登录成功");

        UserDTO userDTO = new UserDTO();
        userDTO.setUserId(userEntity.getId() + "");
        userDTO.setMobile(userEntity.getMobile());
        List<String> roles = new ArrayList<>();
        roles.add(loginType.getName());

        userDTO.setRoles(roles);
        // 用户登录成功之后颁发token
        RefreshDTO token = tokenService.createToken(userDTO);
        resp.setToken(token.getAccessToken().getToken());
        resp.setRefreshToken(token.getRefreshToken().getToken());
        resp.setTokenLifeTime(token.getAccessToken().getLifespan());
        resp.setRefreshLifeTime(token.getRefreshToken().getLifespan());
        return resp;
    }


}
