package com.example.takeaway.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 *
 * 商户端和用户端使用两把不同的密钥：
 * 用商户端密钥签发的令牌，拿到用户端接口验签必然失败，反之亦然。
 * 这种隔离靠的是密码学，而不是判断请求里的 type 字段。
 */
@Component
public class JwtUtil {

    @Value("${takeout.jwt.merchant-secret}")
    private String merchantSecret;

    @Value("${takeout.jwt.user-secret}")
    private String userSecret;

    @Value("${takeout.jwt.expire}")
    private long expire;

    private SecretKey merchantKey;
    private SecretKey userKey;

    /**
     * HS256 要求密钥至少 32 字节，密钥太短会在启动时直接失败
     */
    @PostConstruct
    public void init() {
        this.merchantKey = Keys.hmacShaKeyFor(merchantSecret.getBytes(StandardCharsets.UTF_8));
        this.userKey = Keys.hmacShaKeyFor(userSecret.getBytes(StandardCharsets.UTF_8));
    }

    /** 生成商户端令牌 */
    public String createMerchantToken(Long id, String username, String shopName) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);
        claims.put("username", username);
        claims.put("shopName", shopName);
        claims.put("type", "merchant");
        return build(claims, merchantKey);
    }

    /** 生成用户端令牌 */
    public String createUserToken(Long id, String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", id);
        claims.put("username", username);
        claims.put("type", "user");
        return build(claims, userKey);
    }

    /**
     * 载荷只是 Base64Url 编码，不是加密，任何人拿到令牌都能看到内容，
     * 所以绝不能往里面放密码等敏感信息。
     */
    private String build(Map<String, Object> claims, SecretKey key) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expire))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /** 解析商户端令牌，失败返回 null */
    public Claims parseMerchantToken(String token) {
        return parse(token, merchantKey);
    }

    /** 解析用户端令牌，失败返回 null */
    public Claims parseUserToken(String token) {
        return parse(token, userKey);
    }

    /**
     * 过期、签名不对、格式错误、密钥不匹配全部归为 null，
     * 调用方只需要判断有没有解析出载荷
     */
    private Claims parse(String token, SecretKey key) {
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            return null;
        }
    }
}
