package com.example.takeaway.vo;

/**
 * 验证码返回数据：captchaId 用于登录时回传，image 是 Base64 图片
 */
public class CaptchaVO {

    private final String captchaId;
    private final String image;

    public CaptchaVO(String captchaId, String image) {
        this.captchaId = captchaId;
        this.image = image;
    }

    public String getCaptchaId() {
        return captchaId;
    }

    public String getImage() {
        return image;
    }
}
