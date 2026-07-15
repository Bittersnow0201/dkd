package com.dkd.http.controller;

import com.dkd.entity.UserEntity;
import com.dkd.http.request.LoginReq;
import com.dkd.http.request.UserReq;
import com.dkd.http.response.LoginResp;
import com.dkd.http.response.UserResp;
import com.dkd.service.UserService;
import com.dkd.vo.Pager;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {
    private final UserService userService;
    private final DefaultKaptcha kaptcha;
    private final RedisTemplate<String,String> redisTemplate;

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
        //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-获取用户基本信息-----------
        return userService.getUserInfo(id);
        //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-获取用户基本信息-----------
    }

    //update-begin---author:admin ---date:20260714  for：【帝可得】运营PC端-人员列表管理-----------
    /**
     * 人员搜索(列表页)
     */
    @GetMapping("/search")
    public Pager<UserEntity> search(
            @RequestParam(value = "pageIndex", required = false, defaultValue = "1") long pageIndex,
            @RequestParam(value = "pageSize", required = false, defaultValue = "10") long pageSize,
            @RequestParam(value = "userName", required = false, defaultValue = "") String userName,
            @RequestParam(value = "roleId", required = false, defaultValue = "0") Integer roleId,
            @RequestParam(value = "isRepair", required = false) Boolean isRepair) {
        return userService.findPage(pageIndex, pageSize, userName, roleId, isRepair);
    }

    /**
     * 新增人员
     */
    @PostMapping
    public boolean add(@RequestBody UserReq req) {
        return userService.addUser(req);
    }

    /**
     * 修改人员
     */
    @PutMapping("/{id}")
    public boolean update(@PathVariable Integer id, @RequestBody UserReq req) {
        return userService.updateUser(id, req);
    }

    /**
     * 删除人员
     */
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Integer id) {
        return userService.removeById(id);
    }
    //update-end---author:admin ---date:20260714  for：【帝可得】运营PC端-人员列表管理-----------

}
