package com.ruoyi.ecommerce.util;

import com.ruoyi.ecommerce.entity.User;
import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 当前登录用户工具
 * <p>
 * userId 一律从登录态获取，禁止由前端传入，防止越权操作他人数据。
 *
 * @author 胡灵玉
 */
@Component
public class CurrentUserUtil
{
    @Autowired
    private UserMapper userMapper;

    /**
     * 获取当前登录用户名
     */
    public String currentUsername()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null)
        {
            throw new BizException(401, "未登录或登录已失效");
        }
        return authentication.getName();
    }

    /**
     * 获取当前登录用户 ID
     */
    public Long currentUserId()
    {
        String username = currentUsername();
        User user = userMapper.selectByUsername(username);
        if (user == null)
        {
            throw new BizException(401, "当前登录用户不存在");
        }
        return user.getId();
    }

    /**
     * 当前用户是否管理员（ROLE_ADMIN）
     */
    public boolean isAdmin()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities() == null)
        {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
