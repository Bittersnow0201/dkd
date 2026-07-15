package com.dkd.service.impl;

import cn.elegent.token.dto.RefreshDTO;
import cn.elegent.token.refresh.service.TokenService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.LoginType;
import com.dkd.dao.UserDao;
import com.dkd.entity.RoleEntity;
import com.dkd.entity.UserEntity;
import com.dkd.exception.LogicException;
import com.dkd.http.dto.UserDTO;
import com.dkd.http.request.LoginReq;
import com.dkd.http.request.UserReq;
import com.dkd.http.response.LoginResp;
import com.dkd.http.response.UserResp;
import com.dkd.service.PartnerService;
import com.dkd.service.RoleService;
import com.dkd.service.UserService;
import com.dkd.sms.SmsSender;
import com.dkd.utils.BCrypt;
import com.dkd.vo.Pager;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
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

    //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-人员管理-----------
    @Autowired
    private RoleService roleService;
    //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-人员管理-----------

    private UserDao userDao;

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

    //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-人员管理-----------
    @Override
    public Pager<UserEntity> findPage(long pageIndex, long pageSize, String userName, Integer roleId, Boolean isRepair) {
        Page<UserEntity> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<UserEntity> wrapper = new LambdaQueryWrapper<>();
        if (!Strings.isNullOrEmpty(userName)) {
            wrapper.like(UserEntity::getUserName, userName);
        }
        if (roleId != null && roleId > 0) {
            wrapper.eq(UserEntity::getRoleId, roleId);
        }
        if (isRepair != null) {
            wrapper.eq(UserEntity::getRoleCode, Boolean.TRUE.equals(isRepair) ? "1003" : "1002");
        }
        //update-begin---author:admin ---date:20260715  for：【帝可得】人员列表可见管理员及新用户排前-----------
        // 原逻辑排除 roleId=1 会导致「新增管理员后列表看不到」；按 id 倒序，新建人员会出现在列表前面
        wrapper.orderByDesc(UserEntity::getId);
        //update-end---author:admin ---date:20260715  for：【帝可得】人员列表可见管理员及新用户排前-----------
        this.page(page, wrapper);

        Map<Integer, RoleEntity> roleMap = roleService.list().stream()
                .collect(Collectors.toMap(RoleEntity::getRoleId, Function.identity(), (a, b) -> a));
        page.getRecords().forEach(u -> {
            u.setPassword("");
            u.setRole(roleMap.get(u.getRoleId()));
        });
        return Pager.build(page);
    }

    @Override
    public UserResp getUserInfo(Integer id) {
        UserEntity entity = this.getById(id);
        if (entity == null) {
            return null;
        }
        UserResp resp = new UserResp();
        resp.setId(entity.getId());
        resp.setUserId(entity.getId());
        resp.setUserName(entity.getUserName());
        resp.setRegionId(entity.getRegionId());
        resp.setRegionName(entity.getRegionName());
        resp.setMobile(entity.getMobile());
        resp.setImage(entity.getImage());
        resp.setRoleId(entity.getRoleId());
        resp.setRoleCode(entity.getRoleCode());
        resp.setStatus(entity.getStatus());
        RoleEntity role = roleService.getById(entity.getRoleId());
        if (role != null) {
            resp.setRoleName(role.getRoleName());
        }
        return resp;
    }

    @Override
    public boolean addUser(UserReq req) {
        RoleEntity role = roleService.getById(req.getRoleId());
        if (role == null) {
            throw new LogicException("角色不存在");
        }
        UserEntity user = new UserEntity();
        user.setUserName(req.getUserName());
        user.setRegionId(Long.valueOf(req.getRegionId()));
        user.setRegionName(req.getRegionName());
        user.setMobile(req.getMobile());
        user.setLoginName(req.getMobile());
        user.setRoleId(req.getRoleId());
        user.setRoleCode(role.getRoleCode());
        user.setStatus(req.getStatus());
        user.setImage(req.getImage());
        return this.save(user);
    }

    @Override
    public boolean updateUser(Integer id, UserReq req) {
        UserEntity exist = this.getById(id);
        if (exist == null) {
            throw new LogicException("人员不存在");
        }
        RoleEntity role = roleService.getById(req.getRoleId());
        if (role == null) {
            throw new LogicException("角色不存在");
        }
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setUserName(req.getUserName());
        user.setRegionId(Long.valueOf(req.getRegionId()));
        user.setRegionName(req.getRegionName());
        user.setMobile(req.getMobile());
        user.setRoleId(req.getRoleId());
        user.setRoleCode(role.getRoleCode());
        user.setStatus(req.getStatus());
        user.setImage(req.getImage());
        return this.updateById(user);
    }
    //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-人员管理-----------

}
