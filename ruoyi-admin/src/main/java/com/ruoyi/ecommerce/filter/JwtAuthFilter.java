package com.ruoyi.ecommerce.filter;

import com.ruoyi.ecommerce.util.JwtUtil;
import io.jsonwebtoken.Claims;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * JWT 认证过滤器
 * <p>
 * 流程：从请求头 Authorization 提取 Bearer Token → 解析 Token → 校验合法性
 *      → 将用户名与角色封装为 Authentication 写入 SecurityContextHolder。
 * <p>
 * 健壮性要求：Token 缺失、格式错误或已过期时，不抛出未捕获异常，
 * 一律按"未认证"处理并放行到后续过滤链，由 Spring Security 的授权规则决定是否返回 401/403。
 *
 * @author 胡灵玉
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter
{
    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    /** 请求头名称 */
    private static final String HEADER_NAME = "Authorization";

    /** Token 前缀 */
    private static final String TOKEN_PREFIX = "Bearer ";

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException
    {
        try
        {
            String token = resolveToken(request);

            // 已有认证信息时不重复解析
            if (token != null && SecurityContextHolder.getContext().getAuthentication() == null)
            {
                Claims claims = jwtUtil.parseToken(token);
                if (claims != null)
                {
                    String username = claims.getSubject();
                    String role = (String) claims.get(JwtUtil.CLAIM_ROLE);

                    if (username != null && role != null)
                    {
                        // Spring Security 的角色约定：权限串必须以 ROLE_ 为前缀
                        List<SimpleGrantedAuthority> authorities = new ArrayList<SimpleGrantedAuthority>(1);
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(username, null, authorities);
                        authentication.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));

                        // 写入安全上下文，后续 @PreAuthorize 与 getAuthentication().getName() 依赖它
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
                else
                {
                    log.debug("请求 {} 携带的 Token 无效或已过期，按未认证处理", request.getRequestURI());
                }
            }
        }
        catch (Exception e)
        {
            // 兜底：任何解析异常都不允许中断过滤链，清空上下文后按未认证继续
            SecurityContextHolder.clearContext();
            log.debug("JWT 认证过程发生异常，按未认证处理：{}", e.getClass().getSimpleName());
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头提取 Bearer Token
     *
     * @param request HTTP 请求
     * @return token 字符串；缺失或格式不符返回 null
     */
    private String resolveToken(HttpServletRequest request)
    {
        String header = request.getHeader(HEADER_NAME);
        if (header == null || header.trim().isEmpty())
        {
            return null;
        }
        // 严格匹配 "Bearer " 前缀（大小写不敏感处理前缀，便于调试）
        if (!header.regionMatches(true, 0, TOKEN_PREFIX, 0, TOKEN_PREFIX.length()))
        {
            return null;
        }
        String token = header.substring(TOKEN_PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }
}
