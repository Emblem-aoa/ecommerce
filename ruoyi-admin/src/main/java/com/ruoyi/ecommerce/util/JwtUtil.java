package com.ruoyi.ecommerce.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * JWT 工具类
 * <p>
 * Token 结构：Header.Payload.Signature，签名算法 HS256。
 * Payload 中携带 sub（用户名）与 role（角色）声明。
 * 签名密钥从配置文件 jwt.secret 注入，禁止硬编码在 Java 代码中。
 * <p>
 * 说明：使用项目已有的 io.jsonwebtoken:jjwt:0.9.1（与 RuoYi 自身的 TokenService 一致）。
 *
 * @author 胡灵玉
 */
@Component
public class JwtUtil
{
    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    /** 角色声明的 key */
    public static final String CLAIM_ROLE = "role";

    /** 签名密钥，来自 application.yml 的 jwt.secret（长度不少于 32 字节） */
    @Value("${jwt.secret}")
    private String secret;

    /** access_token 有效期（毫秒），来自 jwt.expire */
    @Value("${jwt.expire:7200000}")
    private long expire;

    /** refresh_token 有效期（毫秒），来自 jwt.refresh-expire */
    @Value("${jwt.refresh-expire:604800000}")
    private long refreshExpire;

    /**
     * 生成 access_token
     * Payload 中写入 sub=用户名、role=角色，使用 HS256 签名。
     *
     * @param username 用户名
     * @param role     角色（ADMIN / USER）
     * @return JWT 字符串
     */
    public String generateToken(String username, String role)
    {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expire);
        return Jwts.builder()
                .setSubject(username)
                .claim(CLAIM_ROLE, role)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256, secret.getBytes(StandardCharsets.UTF_8))
                .compact();
    }

    /**
     * 解析 Token 并返回 Claims。
     * Token 无效、被篡改或已过期时返回 null（不抛异常，交由过滤器按未认证处理）。
     *
     * @param token JWT 字符串
     * @return Claims，解析失败返回 null
     */
    public Claims parseToken(String token)
    {
        if (token == null || token.trim().isEmpty())
        {
            return null;
        }
        try
        {
            return Jwts.parser()
                    .setSigningKey(secret.getBytes(StandardCharsets.UTF_8))
                    .parseClaimsJws(token)
                    .getBody();
        }
        catch (Exception e)
        {
            // 仅记录异常类型，不打印 token 内容，避免日志泄露凭证
            log.debug("JWT 解析失败：{}", e.getClass().getSimpleName());
            return null;
        }
    }

    /**
     * 从 Token 中取出用户名（sub 声明）
     */
    public String getUsername(String token)
    {
        Claims claims = parseToken(token);
        return claims == null ? null : claims.getSubject();
    }

    /**
     * 从 Token 中取出角色（role 声明）
     */
    public String getRole(String token)
    {
        Claims claims = parseToken(token);
        if (claims == null)
        {
            return null;
        }
        Object role = claims.get(CLAIM_ROLE);
        return role == null ? null : role.toString();
    }

    /**
     * 校验 Token 是否有效（签名正确且未过期）
     */
    public boolean validateToken(String token)
    {
        return parseToken(token) != null;
    }

    /**
     * access_token 有效期（毫秒），供报告与测试展示
     */
    public long getExpire()
    {
        return expire;
    }

    /**
     * refresh_token 有效期（毫秒），供报告与测试展示
     */
    public long getRefreshExpire()
    {
        return refreshExpire;
    }
}
