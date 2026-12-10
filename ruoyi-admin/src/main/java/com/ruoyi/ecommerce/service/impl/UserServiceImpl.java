package com.ruoyi.ecommerce.service.impl;

import com.ruoyi.ecommerce.dto.ChangePasswordDTO;
import com.ruoyi.ecommerce.dto.LoginDTO;
import com.ruoyi.ecommerce.dto.RegisterDTO;
import com.ruoyi.ecommerce.dto.UpdateProfileDTO;
import com.ruoyi.ecommerce.entity.User;
import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.mapper.UserMapper;
import com.ruoyi.ecommerce.service.UserService;
import com.ruoyi.ecommerce.util.DesensitizeUtil;
import com.ruoyi.ecommerce.util.JwtUtil;
import com.ruoyi.ecommerce.vo.LoginVO;
import com.ruoyi.ecommerce.vo.UserVO;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户业务实现
 *
 * @author 胡灵玉
 */
@Service
public class UserServiceImpl implements UserService
{
    /** 默认注册角色 */
    private static final String ROLE_USER = "USER";

    /** 统一的登录失败提示，避免账号枚举 */
    private static final String LOGIN_FAIL_MSG = "用户名或密码错误";

    @Autowired
    private UserMapper userMapper;

    /** BCrypt 密码编码器（RuoYi 已提供该 Bean） */
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 注册：查重 → 加密 → 入库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto)
    {
        // 1. 用户名查重
        User exist = userMapper.selectByUsername(dto.getUsername());
        if (exist != null)
        {
            throw new BizException("用户名已存在，请更换后重试");
        }

        // 2. BCrypt 加密（每次调用都会自动加随机盐，同一明文两次加密结果不同）
        String encrypted = passwordEncoder.encode(dto.getPassword());

        // 3. 组装实体并入库，默认角色 USER、默认状态 1
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(encrypted);
        user.setNickname(dto.getNickname() == null || dto.getNickname().isEmpty()
                ? dto.getUsername() : dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setRole(ROLE_USER);
        user.setStatus(1);

        userMapper.insert(user);
    }

    /**
     * 登录：查用户 → 校验状态 → matches 校验密码 → 生成 Token
     */
    @Override
    public LoginVO login(LoginDTO dto)
    {
        User user = userMapper.selectByUsername(dto.getUsername());

        // 用户不存在与密码错误返回同一提示，避免账号枚举
        if (user == null)
        {
            throw new BizException(LOGIN_FAIL_MSG);
        }
        if (user.getStatus() == null || user.getStatus() != 1)
        {
            throw new BizException("账号已被禁用，请联系管理员");
        }
        // matches 内部会从密文中取出盐值再哈希，与明文比对
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword()))
        {
            throw new BizException(LOGIN_FAIL_MSG);
        }

        // 生成 Token，Payload 写入 sub=用户名、role=角色
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        LoginVO vo = new LoginVO();
        vo.setAccessToken(token);
        vo.setUsername(user.getUsername());
        vo.setRole(user.getRole());
        return vo;
    }

    /**
     * 取当前登录用户名，再查库转 VO
     */
    @Override
    public UserVO getCurrentUserVO()
    {
        return toUserVO(currentUser());
    }

    @Override
    public User getByUsername(String username)
    {
        return userMapper.selectByUsername(username);
    }

    /**
     * 修改个人资料
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UpdateProfileDTO dto)
    {
        User current = currentUser();
        User update = new User();
        update.setId(current.getId());
        update.setNickname(dto.getNickname());
        update.setPhone(dto.getPhone());
        update.setEmail(dto.getEmail());
        userMapper.updateProfile(update);
    }

    /**
     * 修改密码：先校验原密码，再加密新密码入库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(ChangePasswordDTO dto)
    {
        User current = currentUser();
        // 必须校验原密码，禁止仅凭登录态直接改密
        if (!passwordEncoder.matches(dto.getOldPassword(), current.getPassword()))
        {
            throw new BizException("原密码不正确");
        }
        if (passwordEncoder.matches(dto.getNewPassword(), current.getPassword()))
        {
            throw new BizException("新密码不能与原密码相同");
        }
        userMapper.updatePassword(current.getId(), passwordEncoder.encode(dto.getNewPassword()));
    }

    @Override
    public List<UserVO> listUsers(String keyword)
    {
        List<User> users = userMapper.selectList(keyword);
        List<UserVO> list = new ArrayList<UserVO>(users.size());
        for (User u : users)
        {
            list.add(toUserVO(u));
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id)
    {
        User target = userMapper.selectById(id);
        if (target == null)
        {
            throw new BizException("用户不存在");
        }
        if ("ADMIN".equals(target.getRole()))
        {
            throw new BizException("不允许删除管理员账号");
        }
        userMapper.deleteById(id);
    }

    /**
     * 实体转 VO：不拷贝 password，手机号与邮箱做脱敏
     */
    @Override
    public UserVO toUserVO(User user)
    {
        if (user == null)
        {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setPhone(DesensitizeUtil.phone(user.getPhone()));
        vo.setEmail(DesensitizeUtil.email(user.getEmail()));
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    /**
     * 从 SecurityContext 取当前登录用户名，再查库。
     * 使用 getName() 获取用户名，是本实验要求的标准写法。
     */
    private User currentUser()
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null)
        {
            throw new BizException(401, "未登录或登录已失效");
        }
        String username = authentication.getName();
        User user = userMapper.selectByUsername(username);
        if (user == null)
        {
            throw new BizException(401, "当前登录用户不存在");
        }
        return user;
    }
}
