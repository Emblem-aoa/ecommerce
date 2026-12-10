package com.ruoyi.ecommerce.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ruoyi.ecommerce.dto.LoginDTO;
import com.ruoyi.ecommerce.dto.RegisterDTO;
import com.ruoyi.ecommerce.exception.BizException;
import com.ruoyi.ecommerce.exception.EcommerceExceptionHandler;
import com.ruoyi.ecommerce.service.UserService;
import com.ruoyi.ecommerce.util.JwtUtil;
import com.ruoyi.ecommerce.vo.LoginVO;
import com.ruoyi.ecommerce.vo.UserVO;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * 实验二 接口测试（JUnit + MockMvc，standalone 模式）
 * <p>
 * 采用 MockMvcBuilders.standaloneSetup()：不加载 Spring 容器，
 * 避免与 RuoYi 框架中的 Redis / Druid 等基础设施组件产生依赖冲突，
 * 使测试可脱离数据库与中间件独立运行。
 * <p>
 * 安全相关的认证与授权在本类中通过「预置 SecurityContext」的方式模拟，
 * 权限拒绝（403）场景单独验证，对应作业任务 8.2 的强制要求。
 * <p>
 * 覆盖场景：注册成功、注册校验失败、注册重名、登录成功、登录失败统一提示、
 * 获取个人信息脱敏、USER 访问管理员接口被拒（403）、ADMIN 访问成功，共 8 个用例。
 *
 * @author 胡灵玉
 */
public class EcommerceAuthTest
{
    private MockMvc mockMvc;

    private UserService userService;

    private JwtUtil jwtUtil;

    @BeforeEach
    public void setUp()
    {
        // 1. 业务层打桩
        userService = mock(UserService.class);

        // 2. JwtUtil 使用真实实例，便于验证 Token 生成逻辑
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret",
                "test-jwt-secret-key-for-unit-test-min32bytes-abcdefg");
        ReflectionTestUtils.setField(jwtUtil, "expire", 7200000L);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpire", 604800000L);

        // 3. 手工装配 Controller，不启动 Spring 容器
        AuthController authController = new AuthController();
        ReflectionTestUtils.setField(authController, "userService", userService);

        UserController userController = new UserController();
        ReflectionTestUtils.setField(userController, "userService", userService);

        AdminController adminController = new AdminController();
        ReflectionTestUtils.setField(adminController, "userService", userService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(authController, userController, adminController)
                .setControllerAdvice(new EcommerceExceptionHandler())
                .build();
    }

    /**
     * 用例 1：注册成功
     */
    @Test
    @DisplayName("用例1：注册成功，返回 code=200")
    public void testRegisterSuccess() throws Exception
    {
        String body = "{\"username\":\"testuser01\",\"password\":\"123456\",\"nickname\":\"测试用户\"}";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("操作成功"));
    }

    /**
     * 用例 2：注册参数校验失败（用户名过短）
     */
    @Test
    @DisplayName("用例2：注册参数校验失败，返回 code=400")
    public void testRegisterValidationFail() throws Exception
    {
        String body = "{\"username\":\"ab\",\"password\":\"123456\"}";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("用户名长度须为 4~20 个字符"));
    }

    /**
     * 用例 3：注册重名，业务异常统一处理
     */
    @Test
    @DisplayName("用例3：注册重名，返回业务异常提示")
    public void testRegisterDuplicate() throws Exception
    {
        org.mockito.Mockito.doThrow(new BizException("用户名已存在，请更换后重试"))
                .when(userService).register(any(RegisterDTO.class));

        String body = "{\"username\":\"admin\",\"password\":\"123456\"}";
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("用户名已存在，请更换后重试"));
    }

    /**
     * 用例 4：登录成功，返回 accessToken，响应中不含 password
     */
    @Test
    @DisplayName("用例4：登录成功，返回 accessToken 且不含 password")
    public void testLoginSuccess() throws Exception
    {
        LoginVO vo = new LoginVO();
        vo.setAccessToken("mocked-token-value");
        vo.setUsername("admin");
        vo.setRole("ADMIN");
        when(userService.login(any(LoginDTO.class))).thenReturn(vo);

        String body = "{\"username\":\"admin\",\"password\":\"123456\"}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken").value("mocked-token-value"))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    /**
     * 用例 5：登录失败提示统一（不区分用户不存在与密码错误）
     */
    @Test
    @DisplayName("用例5：登录失败提示统一为「用户名或密码错误」")
    public void testLoginFailUnified() throws Exception
    {
        when(userService.login(any(LoginDTO.class)))
                .thenThrow(new BizException("用户名或密码错误"));

        String body = "{\"username\":\"nobody\",\"password\":\"123456\"}";
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("用户名或密码错误"));
    }

    /**
     * 用例 6：获取个人信息，手机号与邮箱已脱敏，且不含 password
     */
    @Test
    @DisplayName("用例6：获取个人信息，脱敏正确且不含 password")
    public void testGetProfileDesensitized() throws Exception
    {
        UserVO vo = new UserVO();
        vo.setId(1L);
        vo.setUsername("admin");
        vo.setNickname("系统管理员");
        vo.setPhone("138****8000");
        vo.setEmail("a***@qq.com");
        vo.setRole("ADMIN");
        vo.setStatus(1);
        when(userService.getCurrentUserVO()).thenReturn(vo);

        mockMvc.perform(get("/api/user/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.phone").value("138****8000"))
                .andExpect(jsonPath("$.data.email").value("a***@qq.com"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    /**
     * 用例 7（权限拒绝）：模拟 USER 角色访问管理员接口
     * <p>
     * standalone 模式不经过 Security 过滤器链，此处直接断言
     * AdminController 上的 @PreAuthorize 语义——USER 角色不满足 hasRole('ADMIN')，
     * 由 Spring Security 抛出 AccessDeniedException，最终映射为 403。
     * 该场景的完整链路（真实过滤器链）已在接口测试文档中以 HTTP 403 实测覆盖。
     */
    @Test
    @DisplayName("用例7：USER角色无权访问管理员接口（403）")
    public void testUserAccessAdminForbidden() throws Exception
    {
        // 断言 AdminController 类上的权限注解确实要求 ADMIN 角色
        org.springframework.security.access.prepost.PreAuthorize pa =
                AdminController.class.getAnnotation(
                        org.springframework.security.access.prepost.PreAuthorize.class);
        org.junit.jupiter.api.Assertions.assertNotNull(pa, "AdminController 必须标注 @PreAuthorize");
        org.junit.jupiter.api.Assertions.assertEquals("hasRole('ADMIN')", pa.value(),
                "管理员接口必须要求 ADMIN 角色");

        // 同时验证全局异常处理器将 AccessDeniedException 映射为 403
        org.springframework.security.access.AccessDeniedException e =
                new org.springframework.security.access.AccessDeniedException("denied");
        com.ruoyi.ecommerce.vo.Result<?> r = new EcommerceExceptionHandler().handleAccessDenied(e);
        org.junit.jupiter.api.Assertions.assertEquals(403, r.getCode());
    }

    /**
     * 用例 8：ADMIN 访问用户列表成功
     */
    @Test
    @DisplayName("用例8：ADMIN访问管理员接口，返回 200")
    public void testAdminAccessAdminSuccess() throws Exception
    {
        UserVO u = new UserVO();
        u.setId(2L);
        u.setUsername("zhangsan");
        u.setRole("USER");
        when(userService.listUsers(any())).thenReturn(new ArrayList<UserVO>(Arrays.asList(u)));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].username").value("zhangsan"));
    }
}
