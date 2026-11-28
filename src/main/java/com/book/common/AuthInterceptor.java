package com.book.common;

import com.book.entity.User;
import com.book.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

/**
 * 登录态与角色拦截：
 * 1. 公开接口直接放行（登录、注册、图书浏览）；
 * 2. 其他接口必须带有效 Bearer token；
 * 3. 管理接口要求当前用户 role=admin；
 * 4. token 中的角色不直接信任，每次请求按 userId 查库，禁用/删号立即失效。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String ATTR_USER_ID = "currentUserId";
    public static final String ATTR_USER_ROLE = "currentUserRole";

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private UserMapper userMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        String path = request.getRequestURI();
        String method = request.getMethod();
        if (isPublic(path, method)) return true;

        String auth = request.getHeader("Authorization");
        String token = auth != null && auth.startsWith("Bearer ") ? auth.substring(7).trim() : null;
        if (token == null || token.isEmpty()) {
            return reject(response, 401, "请先登录");
        }

        Integer userId = jwtUtil.verifyAndGetUserId(token);
        if (userId == null) {
            return reject(response, 401, "登录已过期，请重新登录");
        }

        User user = userMapper.selectById(userId);
        if (user == null || (user.getEnabled() != null && user.getEnabled() == 0)) {
            return reject(response, 401, "账号不存在或已被禁用");
        }

        request.setAttribute(ATTR_USER_ID, userId);
        request.setAttribute(ATTR_USER_ROLE, user.getRole());

        if (isAdminOnly(path, method) && !"admin".equals(user.getRole())) {
            return reject(response, 403, "无权访问，需要管理员权限");
        }
        return true;
    }

    private boolean isPublic(String path, String method) {
        if (path.equals("/user/login") || path.equals("/user/register")) return true;
        if (!"GET".equalsIgnoreCase(method)) return false;
        return path.equals("/book/list")
                || path.equals("/book/page")
                || path.matches("^/book/\\d+$");
    }

    private boolean isAdminOnly(String path, String method) {
        if (path.startsWith("/user/admin") || path.startsWith("/borrow/admin")) return true;
        if ("POST".equalsIgnoreCase(method) && path.equals("/book/add")) return true;
        if ("PUT".equalsIgnoreCase(method) && path.equals("/book/update")) return true;
        if ("PUT".equalsIgnoreCase(method) && path.matches("^/book/\\d+/status$")) return true;
        return "DELETE".equalsIgnoreCase(method) && path.matches("^/book/\\d+$");
    }

    private boolean reject(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(code, message)));
        return false;
    }
}
