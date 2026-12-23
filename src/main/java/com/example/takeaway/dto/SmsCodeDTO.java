package com.example.takeaway.dto;

/**
 * 发送短信验证码请求：只需要手机号
 */
public class SmsCodeDTO {

    private String phone;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
