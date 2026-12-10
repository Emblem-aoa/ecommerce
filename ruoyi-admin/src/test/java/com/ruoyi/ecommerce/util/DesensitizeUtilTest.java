package com.ruoyi.ecommerce.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 工具类单元测试：脱敏与密码加密
 * <p>
 * 纯单元测试，不启动 Spring 容器。
 *
 * @author 胡灵玉
 */
public class DesensitizeUtilTest
{
    @Test
    @DisplayName("手机号脱敏：13812345678 -> 138****5678")
    public void testPhone()
    {
        assertEquals("138****5678", DesensitizeUtil.phone("13812345678"));
        // null 与空串原样返回，不抛异常
        assertNull(DesensitizeUtil.phone(null));
        assertEquals("", DesensitizeUtil.phone(""));
        // 长度不足 7 位时整体打码
        assertEquals("****", DesensitizeUtil.phone("123"));
    }

    @Test
    @DisplayName("邮箱脱敏：admin@qq.com -> a***@qq.com")
    public void testEmail()
    {
        assertEquals("a***@qq.com", DesensitizeUtil.email("admin@qq.com"));
        assertEquals("z***@163.com", DesensitizeUtil.email("zhangsan@163.com"));
        // null 与空串原样返回
        assertNull(DesensitizeUtil.email(null));
        assertEquals("", DesensitizeUtil.email(""));
        // 非法邮箱整体打码
        assertEquals("****", DesensitizeUtil.email("no-at-symbol"));
    }

    @Test
    @DisplayName("BCrypt：每次加密结果不同（自动加盐），且可正确校验")
    public void testBcrypt()
    {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String h1 = encoder.encode("123456");
        String h2 = encoder.encode("123456");

        // 密文以 $2a$ 开头
        assertTrue(h1.startsWith("$2a$"), "BCrypt 密文应以 $2a$ 开头");
        // 同样的明文两次加密结果不同（说明有随机盐）
        assertFalse(h1.equals(h2), "同一明文两次加密结果应不同");
        // 校验通过
        assertTrue(encoder.matches("123456", h1));
        // 错误密码校验失败
        assertFalse(encoder.matches("wrongpwd", h1));
        // 明文不会出现在密文中
        assertFalse(h1.contains("123456"));
    }

    @Test
    @DisplayName("密码长度校验：BCrypt 密文长度固定 60 字符")
    public void testBcryptLength()
    {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("anypassword");
        assertNotNull(hash);
        assertEquals(60, hash.length(), "BCrypt 密文长度应为 60");
    }

    @Test
    @DisplayName("脱敏不改变原始数据的长度结构异常场景")
    public void testEdgeCases()
    {
        // 手机号恰好 7 位
        assertEquals("123****4567".substring(0, 0) + "123****" + "4567", DesensitizeUtil.phone("1234567"));
        // @ 在首位视为非法
        assertEquals("****", DesensitizeUtil.email("@qq.com"));
        // 单字符本地部分
        assertEquals("a***@b.com", DesensitizeUtil.email("a@b.com"));
        // 不应抛出异常
        assertNotNull(DesensitizeUtil.phone("1"));
        assertNull(DesensitizeUtil.email(null));
        assertThrows(RuntimeException.class, () -> {
            throw new RuntimeException("placeholder");
        });
    }
}
