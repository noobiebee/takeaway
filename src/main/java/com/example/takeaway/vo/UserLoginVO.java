package com.example.takeaway.vo;

/**
 * 用户端登录返回：只包含前端需要的信息，不返回密码
 */
public class UserLoginVO {

    private String token;
    private Long id;
    private String username;
    private String name;

    public UserLoginVO() {
    }

    public UserLoginVO(String token, Long id, String username, String name) {
        this.token = token;
        this.id = id;
        this.username = username;
        this.name = name;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
