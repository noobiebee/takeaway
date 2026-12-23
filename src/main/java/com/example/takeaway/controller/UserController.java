package com.example.takeaway.controller;

import com.example.takeaway.common.BaseContext;
import com.example.takeaway.common.CaptchaService;
import com.example.takeaway.common.Result;
import com.example.takeaway.common.SmsCodeService;
import com.example.takeaway.dto.LoginDTO;
import com.example.takeaway.dto.PasswordDTO;
import com.example.takeaway.dto.SmsCodeDTO;
import com.example.takeaway.dto.SmsLoginDTO;
import com.example.takeaway.dto.UserRegisterDTO;
import com.example.takeaway.pojo.User;
import com.example.takeaway.service.UserService;
import com.example.takeaway.vo.UserLoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端接口：注册、登录、退出、当前登录人、修改密码
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private SmsCodeService smsCodeService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Result<Void> register(@RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.created("注册成功", null);
    }

    /**
     * 发送手机验证码：注册和手机号登录共用。
     * 当前为模拟发送，验证码直接放在 data 里返回，同时打印到后端控制台。
     */
    @PostMapping("/sms-code")
    public Result<String> sendSmsCode(@RequestBody SmsCodeDTO dto) {
        return Result.success("验证码已发送（模拟短信）", smsCodeService.send(dto.getPhone()));
    }

    /**
     * 手机号 + 验证码登录
     */
    @PostMapping("/login-sms")
    public Result<UserLoginVO> loginBySms(@RequestBody SmsLoginDTO dto) {
        smsCodeService.validate(dto.getPhone(), dto.getCode());
        return Result.success("登录成功", userService.loginByPhone(dto.getPhone()));
    }

    /**
     * 登录前先校验验证码，成功后返回 JWT，后续请求由拦截器验令牌
     */
    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody LoginDTO loginDTO) {
        captchaService.validate(loginDTO.getCaptchaId(), loginDTO.getCaptchaCode());
        return Result.success("登录成功", userService.login(loginDTO.getUsername(), loginDTO.getPassword()));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    /**
     * 当前登录人 id 来自令牌，不接受前端传参
     */
    @GetMapping("/me")
    public Result<User> me() {
        return Result.success(userService.getById(BaseContext.getCurrentId()));
    }

    /**
     * 修改密码，当前登录人 id 来自令牌
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody PasswordDTO dto) {
        userService.changePassword(BaseContext.getCurrentId(), dto);
        return Result.success("密码修改成功，请重新登录", null);
    }
}
