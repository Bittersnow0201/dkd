package com.dkd.service.impl;

import cn.elegent.token.dto.RefreshDTO;
import cn.elegent.token.refresh.service.TokenService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dkd.config.constant.LoginType;
import com.dkd.dao.PartnerDao;
import com.dkd.entity.PartnerEntity;
import com.dkd.http.dto.UserDTO;
import com.dkd.http.request.LoginReq;
import com.dkd.http.request.PartnerUpdatePwdReq;
import com.dkd.http.response.LoginResp;
import com.dkd.service.PartnerService;
import com.dkd.utils.BCrypt;
import com.dkd.vo.Pager;
import com.dkd.vo.PartnerVO;
import com.google.common.base.Strings;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Administrator
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerServiceImpl extends ServiceImpl<PartnerDao, PartnerEntity> implements PartnerService {
    private final RedisTemplate<String, String> redisTemplate;

    @Autowired
    private TokenService tokenService;

    @Override
    public LoginResp login(LoginReq req) throws IOException {
        LoginResp resp = new LoginResp();
        resp.setSuccess(false);
        String code = redisTemplate.opsForValue().get(req.getClientToken());
        if (Strings.isNullOrEmpty(code)) {
            resp.setMsg("验证码错误");
            return resp;
        }
        if (!req.getCode().equals(code)) {
            resp.setMsg("验证码错误");
            return resp;
        }

        PartnerEntity partnerEntity = this.getOne(Wrappers.<PartnerEntity>lambdaQuery().eq(PartnerEntity::getAccount, req.getAccount()));
        if (partnerEntity == null) {
            resp.setMsg("不存在该账户");
            return resp;
        }
        if (!BCrypt.checkpw(req.getPassword(), partnerEntity.getPassword())) {
            resp.setMsg("账号或密码错误");
            return resp;
        }
        resp.setSuccess(true);
        resp.setUserName(partnerEntity.getName());
        resp.setUserId(partnerEntity.getId());
        resp.setMsg("登录成功");

        UserDTO userDTO = new UserDTO();
        userDTO.setUserId(partnerEntity.getId() + "");
        userDTO.setMobile(partnerEntity.getMobile());
        List<String> roles = new ArrayList<>();
        //合作商
        roles.add(LoginType.LOGIN_PARTNER.getName());
        userDTO.setRoles(roles);
        // 生成token
        RefreshDTO token = tokenService.createToken(userDTO);
        resp.setToken(token.getAccessToken().getToken());
        resp.setRefreshToken(token.getRefreshToken().getToken());
        resp.setTokenLifeTime(token.getAccessToken().getLifespan());
        resp.setRefreshLifeTime(token.getRefreshToken().getLifespan());
        return resp;
    }

    //update-begin---author:admin ---date:20260710  for：【帝可得】合作商PC端-修改密码+信息管理功能-----------
    @Override
    public Pager<PartnerVO> search(long pageIndex, long pageSize, String name) {
        Page<PartnerEntity> page = new Page<>(pageIndex, pageSize);
        // 构建查询条件
        LambdaQueryWrapper<PartnerEntity> wrapper = Wrappers.<PartnerEntity>lambdaQuery();
        if (!Strings.isNullOrEmpty(name)) {
            wrapper.like(PartnerEntity::getName, name);
        }
        wrapper.orderByAsc(PartnerEntity::getId);

        // 执行分页查询
        Page<PartnerEntity> resultPage = this.page(page, wrapper);

        // 转换为VO
        List<PartnerVO> voList = resultPage.getRecords().stream()
                .map(entity -> {
                    PartnerVO vo = new PartnerVO();
                    BeanUtils.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());

        // 构建分页结果
        Pager<PartnerVO> pager = new Pager<>();
        pager.setPageIndex(resultPage.getCurrent());
        pager.setPageSize(resultPage.getSize());
        pager.setTotalCount(resultPage.getTotal());
        pager.setCurrentPageRecords(voList);

        return pager;
    }

    @Override
    public Boolean updatePwd(Integer id, PartnerUpdatePwdReq req) {
        PartnerEntity partner = this.getById(id);
        if (partner == null) {
            return false;
        }
        // 校验旧密码
        if (!BCrypt.checkpw(req.getPassword(), partner.getPassword())) {
            return false;
        }
        // 加密新密码并更新
        String newPwd = BCrypt.hashpw(req.getNewPassword(), BCrypt.gensalt());
        partner.setPassword(newPwd);
        return this.updateById(partner);
    }

    @Override
    public PartnerVO getPartnerById(Integer id) {
        PartnerEntity partner = this.getById(id);
        if (partner == null) {
            return null;
        }
        PartnerVO vo = new PartnerVO();
        BeanUtils.copyProperties(partner, vo);
        return vo;
    }

    @Override
    public Boolean updatePartnerInfo(Integer id, PartnerEntity partner) {
        PartnerEntity dbPartner = this.getById(id);
        if (dbPartner == null) {
            return false;
        }
        // 只更新允许修改的字段
        LambdaUpdateWrapper<PartnerEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(PartnerEntity::getId, id);
        if (!Strings.isNullOrEmpty(partner.getName())) {
            wrapper.set(PartnerEntity::getName, partner.getName());
        }
        if (!Strings.isNullOrEmpty(partner.getContact())) {
            wrapper.set(PartnerEntity::getContact, partner.getContact());
        }
        if (!Strings.isNullOrEmpty(partner.getMobile())) {
            wrapper.set(PartnerEntity::getMobile, partner.getMobile());
        }
        if (!Strings.isNullOrEmpty(partner.getPhone())) {
            wrapper.set(PartnerEntity::getPhone, partner.getPhone());
        }
        if (!Strings.isNullOrEmpty(partner.getEmail())) {
            wrapper.set(PartnerEntity::getEmail, partner.getEmail());
        }
        if (!Strings.isNullOrEmpty(partner.getProvince())) {
            wrapper.set(PartnerEntity::getProvince, partner.getProvince());
        }
        if (!Strings.isNullOrEmpty(partner.getCity())) {
            wrapper.set(PartnerEntity::getCity, partner.getCity());
        }
        if (!Strings.isNullOrEmpty(partner.getCounty())) {
            wrapper.set(PartnerEntity::getCounty, partner.getCounty());
        }
        if (!Strings.isNullOrEmpty(partner.getAddr())) {
            wrapper.set(PartnerEntity::getAddr, partner.getAddr());
        }
        return this.update(wrapper);
    }

    @Override
    public Boolean create(PartnerEntity partner) {
        // BCrypt加密密码
        String encodedPwd = BCrypt.hashpw(partner.getPassword(), BCrypt.gensalt());
        partner.setPassword(encodedPwd);
        return this.save(partner);
    }

    @Override
    public Boolean deleteById(Integer id) {
        return this.removeById(id);
    }

    @Override
    public Boolean resetPwd(Integer id) {
        PartnerEntity partner = this.getById(id);
        if (partner == null) {
            return false;
        }
        // 重置为默认密码
        String defaultPwd = BCrypt.hashpw("123456", BCrypt.gensalt());
        partner.setPassword(defaultPwd);
        return this.updateById(partner);
    }
    //update-end---author:admin ---date:20260710  for：【帝可得】合作商PC端-修改密码+信息管理功能-----------
}
