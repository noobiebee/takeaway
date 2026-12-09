package com.example.takeaway.vo;

/**
 * 商户端登录返回：只包含前端需要的信息，不返回密码
 */
public class MerchantLoginVO {

    private String token;
    private Long id;
    private String username;
    private String shopName;

    public MerchantLoginVO() {
    }

    public MerchantLoginVO(String token, Long id, String username, String shopName) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.shopName = shopName;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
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

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }
}
