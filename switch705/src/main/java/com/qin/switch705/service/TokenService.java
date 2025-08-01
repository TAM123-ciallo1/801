package com.qin.switch705.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import static io.jsonwebtoken.security.Keys.hmacShaKeyFor;

@Service
public class TokenService {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration}")
    private Long expiration;
    @Value("${jwt.refreshBeforeExpiration:600}")
    private Long refreshBeforeExpiration;
    // 生成Token
    public String generateToken(String subject) {
        Map<String, Object> claims = new HashMap<>();
        return Jwts.builder()//JWT构造器生成JWT各部分
                .setClaims(claims)//空声明
                .setSubject(subject)//电话
                .setIssuedAt(new Date())//当前时间
                .setExpiration(new Date(System.currentTimeMillis() + expiration * 1000))
                .signWith(hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(hmacShaKeyFor(secret.getBytes()))
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getSubjectFromToken(String token) {//从token提取电话
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(hmacShaKeyFor(secret.getBytes()))
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }
    public Long getExpirationSeconds() {
        return expiration;
    }
    public boolean isTokenAboutToExpire(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(hmacShaKeyFor(secret.getBytes()))
                .build()
                .parseClaimsJws(token)
                .getBody();

        // 如果当前时间加上刷新窗口 > 过期时间那么接下来需要刷新
        Date refreshTime = new Date(System.currentTimeMillis() + refreshBeforeExpiration * 1000);
        return refreshTime.after(claims.getExpiration());
    }
}