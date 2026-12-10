package com.ruoyi.ecommerce.util;

/**
 * 数据脱敏工具类
 * <p>
 * 手机号：13800138000 -> 138****8000
 * 邮箱：  admin@qq.com -> a***@qq.com
 * <p>
 * 对所有 null、空串、长度异常值均做健壮处理，不抛异常。
 *
 * @author 胡灵玉
 */
public final class DesensitizeUtil
{
    private DesensitizeUtil()
    {
    }

    /**
     * 手机号脱敏：保留前 3 位与后 4 位，中间用 **** 替代。
     * 例：13812345678 -> 138****5678
     *
     * @param phone 原始手机号
     * @return 脱敏后的手机号；入参为空时原样返回
     */
    public static String phone(String phone)
    {
        if (phone == null || phone.trim().isEmpty())
        {
            return phone;
        }
        String p = phone.trim();
        // 长度不足 7 位时无法保留前后各 3/4 位，整体打码处理
        if (p.length() < 7)
        {
            return "****";
        }
        String prefix = p.substring(0, 3);
        String suffix = p.substring(p.length() - 4);
        return prefix + "****" + suffix;
    }

    /**
     * 邮箱脱敏：保留 @ 前首字母，@ 前其余部分用 *** 替代，域名保留。
     * 例：admin@qq.com -> a***@qq.com
     *
     * @param email 原始邮箱
     * @return 脱敏后的邮箱；入参为空时原样返回
     */
    public static String email(String email)
    {
        if (email == null || email.trim().isEmpty())
        {
            return email;
        }
        String e = email.trim();
        int atIndex = e.indexOf('@');
        // 不含 @ 或 @ 在首位，视为非法邮箱，整体打码
        if (atIndex <= 0)
        {
            return "****";
        }
        String localPart = e.substring(0, atIndex);
        String domainPart = e.substring(atIndex);
        // @ 前只有一个字符时，保留首字母 + ***
        String maskedLocal = localPart.charAt(0) + "***";
        return maskedLocal + domainPart;
    }
}
