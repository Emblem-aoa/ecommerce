package com.ruoyi.ecommerce.mapper;

import com.ruoyi.ecommerce.entity.User;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户 Mapper 接口
 * <p>
 * 全部使用 XML 映射方式，SQL 参数一律 #{} 预编译，不写注解 SQL。
 *
 * @author 胡灵玉
 */
@Mapper
public interface UserMapper
{
    /**
     * 按用户名查询用户（用于登录、查重、认证过滤器）
     *
     * @param username 用户名
     * @return 用户对象，不存在返回 null
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 按主键查询用户
     *
     * @param id 用户ID
     * @return 用户对象，不存在返回 null
     */
    User selectById(@Param("id") Long id);

    /**
     * 新增用户（注册）
     * 使用 useGeneratedKeys 回显自增主键
     *
     * @param user 用户对象
     * @return 影响行数
     */
    int insert(User user);

    /**
     * 更新个人资料（昵称、手机号、邮箱）
     *
     * @param user 用户对象，id 必填
     * @return 影响行数
     */
    int updateProfile(User user);

    /**
     * 更新密码
     *
     * @param id         用户ID
     * @param password   新的 BCrypt 密文
     * @return 影响行数
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 查询用户列表（供 ADMIN 使用，支持关键字模糊查询）
     *
     * @param keyword 关键字，可匹配用户名 / 昵称
     * @return 用户集合
     */
    List<User> selectList(@Param("keyword") String keyword);

    /**
     * 按主键删除用户（供 ADMIN 使用）
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
}
