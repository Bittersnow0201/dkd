package com.dkd.http.controller;

import com.dkd.entity.UserEntity;
import com.dkd.http.request.AppUpdatePwdReq;
import com.dkd.http.request.LoginReq;
import com.dkd.http.request.UserReq;
import com.dkd.http.response.AppUserProfileResp;
import com.dkd.http.response.LoginResp;
import com.dkd.http.response.UserResp;
import com.dkd.service.UserService;
import com.dkd.utils.JwtUtil;
import com.dkd.vo.OperatorRespVO;
import com.dkd.vo.Pager;
import com.dkd.vo.UserWorkVO;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;
    private final DefaultKaptcha kaptcha;
    private final RedisTemplate<String,String> redisTemplate;

    @Value("${jwt.secret}")
    private String jwtSecret;

    /**
     * 登录
     *
     * @param req
     * @return
     * @throws IOException
     */
    @PostMapping("/login")
    public LoginResp login(@RequestBody LoginReq req) throws IOException {
        return userService.login(req);
    }

    /**
     * 获取图片验证码
     *
     * @param httpServletRequest
     * @param httpServletResponse
     */
    @GetMapping("/imageCode/{clientToken}")
    public void getImageCode(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, @PathVariable String clientToken) throws IOException {
        ByteArrayOutputStream jpegOutputStream = new ByteArrayOutputStream();
        //生成随机字母+数字(4位) google kaptcha 工具包
        String createText = kaptcha.createText();
        //根据文本构建图片
        BufferedImage challenge = kaptcha.createImage(createText);
        ImageIO.write(challenge, "jpg", jpegOutputStream);
        byte[] captchaChallengeAsJpeg = jpegOutputStream.toByteArray();
        httpServletResponse.setContentType("image/jpeg");
        //获取响应流对象
        ServletOutputStream responseOutputStream = httpServletResponse.getOutputStream();
        //通过响应流对象, 将图片数据输出到客户端
        responseOutputStream.write(captchaChallengeAsJpeg);
        responseOutputStream.flush();
        responseOutputStream.close();
        //将验证码存入redis  2分钟超时
        redisTemplate.boundValueOps(clientToken).set(createText, 120, TimeUnit.SECONDS);
    }

    /**
     * 生成登录手机验证码
     * @param mobile
     */
    @GetMapping("/code/{mobile}")
    public void generateCode(@PathVariable String mobile){
        userService.sendCode(mobile);
    }

    /**
     * 根据ID获取用户信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public UserResp getUserById(@PathVariable Integer id) {
        UserEntity entity = userService.getById(id);
        if (entity == null) {return null;}
        UserResp resp = new UserResp();
        resp.setId(entity.getId());
        resp.setUserName(entity.getUserName());
        resp.setRegionId(entity.getRegionId());
        return resp;
    }

    //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-人员管理-----------
    /**
     * 人员搜索(分页列表)
     */
    @GetMapping("/search")
    public Pager<UserEntity> search(
            @RequestParam(defaultValue = "1") long pageIndex,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) Integer roleId,
            @RequestParam(required = false) Boolean isRepair) {
        return userService.findPage(pageIndex, pageSize, userName, roleId, isRepair);
    }

    /**
     * 获取用户详细信息
     */
    @GetMapping("/info/{id}")
    public UserResp getUserInfo(@PathVariable Integer id) {
        return userService.getUserInfo(id);
    }

    /**
     * 新增人员
     */
    @PostMapping
    public boolean addUser(@RequestBody UserReq req) {
        return userService.addUser(req);
    }

    /**
     * 修改人员
     */
    @PutMapping("/{id}")
    public boolean updateUser(@PathVariable Integer id, @RequestBody UserReq req) {
        return userService.updateUser(id, req);
    }

    /**
     * 删除人员
     */
    @DeleteMapping("/{id}")
    public boolean deleteUser(@PathVariable Integer id) {
        return userService.removeById(id);
    }
    //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-人员管理-----------

    /**
     * 分页查询人员工作量列表
     * @param pageIndex
     * @param pageSize
     * @param userName
     * @param roleId
     * @param isRepair
     * @return
     */
    @GetMapping("/searchUserWork")
    public Pager<UserWorkVO> searchUserWork(
            @RequestParam Long pageIndex,
            @RequestParam Long pageSize,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) Integer roleId,
            @RequestParam(required = false) Boolean isRepair) {
        return userService.searchUserWork(pageIndex, pageSize, userName, roleId, isRepair);
    }

    /**
     * 根据售货机获取运营人员列表
     * @param innerCode
     * @return
     */
    @GetMapping("/operatorList/{innerCode}")
    public List<OperatorRespVO> operatorList(@PathVariable String innerCode) {
        return userService.getOperatorList(innerCode);
    }

    /**
     * 根据售货机获取维修人员列表
     * @param innerCode
     * @return
     */
    @GetMapping("/repairerList/{innerCode}")
    public List<OperatorRespVO> repairerList(@PathVariable String innerCode) {
        return userService.getRepairerList(innerCode);
    }

    /**
     * 获取当前登录用户基本信息（运维App端）
     * @param request
     * @return
     */
    @GetMapping("/profile")
    public AppUserProfileResp getUserProfile(HttpServletRequest request) {
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            return null;
        }
        return userService.getUserProfile(userId);
    }

    /**
     * 修改密码（运维App端，短信验证码+新密码）
     * @param req
     * @return
     */
    @PutMapping("/password")
    public boolean updatePassword(@RequestBody AppUpdatePwdReq req) {
        return userService.updatePassword(req);
    }

    /**
     * 从请求头中解析JWT获取userId
     */
    private Integer getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("access_token");
        if (token == null || token.isEmpty()) {
            return null;
        }
        try {
            Claims claims = JwtUtil.parseJWT(jwtSecret, token);
            Object userIdObj = claims.get("userId");
            if (userIdObj instanceof Integer) {
                return (Integer) userIdObj;
            }
            return Integer.valueOf(userIdObj.toString());
        } catch (Exception e) {
            log.error("解析JWT失败", e);
            return null;
        }
    }
}