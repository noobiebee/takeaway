package com.example.takeaway.controller;

import com.example.takeaway.common.BaseContext;
import com.example.takeaway.common.CaptchaService;
import com.example.takeaway.common.Result;
import com.example.takeaway.dto.LoginDTO;
import com.example.takeaway.dto.PasswordDTO;
import com.example.takeaway.pojo.Merchant;
import com.example.takeaway.service.MerchantService;
import com.example.takeaway.vo.MerchantLoginVO;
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
 * 商户端接口：注册、登录、退出、当前登录人、修改密码
 */
@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private CaptchaService captchaService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Result<Void> register(@RequestBody Merchant merchant) {
        merchantService.register(merchant);
        return Result.created("注册成功", null);
    }

    /**
     * 登录前先校验验证码，成功后返回 JWT，后续请求由拦截器验令牌
     */
    @PostMapping("/login")
    public Result<MerchantLoginVO> login(@RequestBody LoginDTO loginDTO) {
        captchaService.validate(loginDTO.getCaptchaId(), loginDTO.getCaptchaCode());
        return Result.success("登录成功", merchantService.login(loginDTO.getUsername(), loginDTO.getPassword()));
    }

    /**
     * JWT 无状态，服务端不保存会话，退出只需要前端删除令牌
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    /**
     * 当前登录人 id 来自令牌，不接受前端传参
     */
    @GetMapping("/me")
    public Result<Merchant> me() {
        return Result.success(merchantService.getById(BaseContext.getCurrentId()));
    }

    /**
     * 修改密码，当前登录人 id 来自令牌
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody PasswordDTO dto) {
        merchantService.changePassword(BaseContext.getCurrentId(), dto);
        return Result.success("密码修改成功，请重新登录", null);
    }
}
