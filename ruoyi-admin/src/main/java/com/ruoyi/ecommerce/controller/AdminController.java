package com.ruoyi.ecommerce.controller;

import com.ruoyi.ecommerce.service.UserService;
import com.ruoyi.ecommerce.vo.Result;
import com.ruoyi.ecommerce.vo.UserVO;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台管理控制器（仅 ADMIN 可访问）
 * <p>
 * 双重保障：
 *   1) URL 级：SecurityConfig 中 antMatchers("/api/admin/**").hasRole("ADMIN")
 *   2) 方法级：本类各方法上的 @PreAuthorize("hasRole('ADMIN')")
 * <p>
 * 若只有前端隐藏菜单而无服务端校验，攻击者可直接构造请求绕过，
 * 因此权限控制必须放在服务端。
 *
 * @author 胡灵玉
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController
{
    @Autowired
    private UserService userService;

    /**
     * 查询用户列表（支持关键字模糊查询）
     * USER 角色访问将返回 403
     *
     * @param keyword 关键字，可匹配用户名 / 昵称
     * @return 脱敏后的用户列表
     */
    @GetMapping("/users")
    public Result<List<UserVO>> listUsers(
            @RequestParam(value = "keyword", required = false) String keyword)
    {
        return Result.success(userService.listUsers(keyword));
    }

    /**
     * 删除用户
     * 不允许删除管理员账号
     *
     * @param id 用户ID
     * @return 统一结果
     */
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable("id") Long id)
    {
        userService.deleteUser(id);
        return Result.success();
    }
}
