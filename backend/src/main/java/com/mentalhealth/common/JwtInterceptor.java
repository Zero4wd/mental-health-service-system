package com.mentalhealth.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT 认证拦截器：校验 token 并做角色权限控制
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Value("${jwt.header}")
    private String header;

    @Value("${jwt.prefix}")
    private String prefix;

    private final JwtUtil jwtUtil;

    public JwtInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        // 认证模块免登录接口
        if (path.startsWith("/api/auth/login")
                || path.startsWith("/api/auth/register")
                || path.startsWith("/api/auth/forgot-password")
                || path.startsWith("/api/auth/reset-password")) {
            return true;
        }

        String auth = request.getHeader(header);
        if (auth == null || !auth.startsWith(prefix)) {
            writeError(response, 401, "未登录或token缺失");
            return false;
        }
        String token = auth.substring(prefix.length());
        try {
            Long userId = jwtUtil.getUserId(token);
            String role = jwtUtil.getRole(token);
            AuthContext.set(userId, role);

            // 密码变更后使已签发 token 失效
            Long lastChangeAt = PasswordChangeTracker.lastChangeAt(userId);
            if (lastChangeAt != null && jwtUtil.getIssuedAt(token) < lastChangeAt) {
                writeError(response, 401, "登录状态已失效，请重新登录");
                return false;
            }

            if (handler instanceof HandlerMethod) {
                HandlerMethod hm = (HandlerMethod) handler;
                RoleRequired roleRequired = hm.getMethodAnnotation(RoleRequired.class);
                if (roleRequired == null) {
                    roleRequired = hm.getBeanType().getAnnotation(RoleRequired.class);
                }
                if (roleRequired != null && roleRequired.value().length > 0) {
                    boolean ok = false;
                    for (String r : roleRequired.value()) {
                        if (r.equals(role)) {
                            ok = true;
                            break;
                        }
                    }
                    if (!ok) {
                        writeError(response, 403, "无权限访问");
                        return false;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            writeError(response, 401, "登录状态已失效，请重新登录");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }

    private void writeError(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}");
    }
}
