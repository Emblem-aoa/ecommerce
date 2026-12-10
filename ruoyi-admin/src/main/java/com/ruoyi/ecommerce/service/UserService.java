package com.ruoyi.ecommerce.service;

import com.ruoyi.ecommerce.dto.ChangePasswordDTO;
import com.ruoyi.ecommerce.dto.LoginDTO;
import com.ruoyi.ecommerce.dto.RegisterDTO;
import com.ruoyi.ecommerce.dto.UpdateProfileDTO;
import com.ruoyi.ecommerce.entity.User;
import com.ruoyi.ecommerce.vo.LoginVO;
import com.ruoyi.ecommerce.vo.UserVO;
import java.util.List;

/**
 * 用户业务接口
 *
 * @author 胡灵玉
 */
public interface UserService
{
    /**
     * 用户注册
     * 业务顺序：参数校验（由 Controller 的 @Valid 完成）→ 用户名查重 → BCrypt 加密 → 入库（默认角色 USER）
     *
     * @param dto 注册请求
     */
    void register(RegisterDTO dto);

    /**
     * 用户登录
     *
     * @param dto 登录请求
     * @return 登录返回对象（含 access_token）
     */
    LoginVO login(LoginDTO dto);

    /**
     * 获取当前登录用户信息（手机号、邮箱已脱敏）
     *
     * @return 用户信息 VO
     */
    UserVO getCurrentUserVO();

    /**
     * 按用户名获取当前登录用户实体（内部使用，含密文）
     *
     * @param username 用户名
     * @return 用户实体
     */
    User getByUsername(String username);

    /**
     * 修改当前用户个人资料
     *
     * @param dto 资料请求
     */
    void updateProfile(UpdateProfileDTO dto);

    /**
     * 修改当前用户密码（必须校验原密码）
     *
     * @param dto 改密请求
     */
    void changePassword(ChangePasswordDTO dto);

    /**
     * 用户列表（仅 ADMIN），支持关键字查询
     *
     * @param keyword 关键字
     * @return 脱敏后的用户列表
     */
    List<UserVO> listUsers(String keyword);

    /**
     * 删除用户（仅 ADMIN）
     *
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 实体转 VO（含手机号、邮箱脱敏），内置防 password 泄露
     *
     * @param user 用户实体
     * @return 用户信息 VO
     */
    UserVO toUserVO(User user);
}
