package com.example.takeaway.controller;

import com.example.takeaway.common.CaptchaService;
import com.example.takeaway.common.Result;
import com.example.takeaway.vo.CaptchaVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 验证码接口：登录页打开或点击图片时获取一张新验证码
 */
@RestController
@RequestMapping("/api/captcha")
public class CaptchaController {

    private final CaptchaService captchaService;

    public CaptchaController(CaptchaService captchaService) {
        this.captchaService = captchaService;
    }

    @GetMapping
    public Result<CaptchaVO> get() {
        return Result.success(captchaService.generate());
    }
}
