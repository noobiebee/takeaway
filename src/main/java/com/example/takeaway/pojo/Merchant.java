package com.example.takeaway.pojo;

import java.time.LocalDateTime;

/**
 * 商户实体类，对应商户端数据库 takeaway_merchant 中的 merchant 表
 */
public class Merchant {

    private Long id;
    private String username;
    private String password;
    private String shopName;
    private String phone;
    private LocalDateTime createTime;

    public Merchant() {
    }

    public Merchant(Long id, String username, String password, String shopName, String phone, LocalDateTime createTime) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.shopName = shopName;
        this.phone = phone;
        this.createTime = createTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Merchant{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", shopName='" + shopName + '\'' +
                ", phone='" + phone + '\'' +
                ", createTime=" + createTime +
                '}';
    }
}
