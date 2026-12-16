package org.example.springboottext.lostfound.common;

import org.example.springboottext.lostfound.entity.SysUser;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

// 拦截未登录访问和不是管理员的操作
@Component
public class LoginInterceptor implements HandlerInterceptor {
    private static final Set<String> PUBLIC_WRITE = new HashSet<>(Arrays.asList(
            "/api/auth/login", "/api/auth/register", "/login", "/register"));

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        String method = request.getMethod();
        boolean readOnly = "GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method);

        // 只有 /api/admin 开头的管理接口强制要求管理员。
        // 认领审核（/approve、/reject）不在这里拦：发布人也有权审核自己物品的申请，
        // 具体能不能审由 ClaimService.audit 按"发布人或管理员"二次校验，避免拦截器一刀切。
        if (path.startsWith("/api/admin")) {
            SysUser user = SessionUserHolder.current();
            if (user == null || !user.isAdmin()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "需要管理员权限");
                return false;
            }
        }

        if (readOnly && !isProtectedGet(path)) {
            return true;
        }
        if (PUBLIC_WRITE.contains(path)) {
            return true;
        }
        if (SessionUserHolder.current() == null) {
            // 页面请求跳到登录页，带上原地址，登录完自动回来；接口请求才返回 401
            if (readOnly && !path.startsWith("/api/")) {
                String query = request.getQueryString();
                String back = path + (query == null ? "" : "?" + query);
                try {
                    back = java.net.URLEncoder.encode(back, "UTF-8");
                } catch (java.io.UnsupportedEncodingException ignored) {
                }
                response.sendRedirect(request.getContextPath() + "/login?back=" + back);
            } else {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "请先登录");
            }
            return false;
        }
        return true;
    }

    // 这几个页面也得登录才能看
    private boolean isProtectedGet(String path) {
        return path.startsWith("/claims") || path.startsWith("/profile")
                || path.startsWith("/api/claims") || path.startsWith("/api/users")
                || path.endsWith("/new") || path.endsWith("/edit");
    }
}
