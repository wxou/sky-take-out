package com.freshgo.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    /**
     * 根据密钥字符串生成 HMAC-SHA256 签名密钥
     */
    private static Key getKey(String secretKey) {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 创建 JWT
     *
     * @param secretKey 签名密钥
     * @param ttlMillis 过期时间（毫秒）
     * @param claims    自定义声明（如 empId、userId）
     * @return JWT 字符串
     */
    public static String createJWT(String secretKey, long ttlMillis, Map<String, Object> claims) {
        long expMillis = System.currentTimeMillis() + ttlMillis;
        Date exp = new Date(expMillis);

        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(exp)
                .signWith(getKey(secretKey), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析并验证 JWT，签名不匹配或已过期会抛出异常
     *
     * @param secretKey 签名密钥（需与签发时一致）
     * @param token     JWT 字符串
     * @return Claims 声明体，可从中取出自定义字段
     */
    public static Claims parseJWT(String secretKey, String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getKey(secretKey))
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
