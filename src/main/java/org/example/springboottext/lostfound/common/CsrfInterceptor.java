package org.example.springboottext.lostfound.common;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.UUID;

//拦截 POST/PUT/DELETE 请求，没有 CSRF token 的直接拦掉
@Component
public class CsrfInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 没有会话就新建一个，保证每个访问者都能拿到自己的 token（否则首次直接 POST 会空指针）
        HttpSession session = request.getSession(true);
        if (session.getAttribute(SessionUserHolder.CSRF_KEY) == null) {
            session.setAttribute(SessionUserHolder.CSRF_KEY, UUID.randomUUID().toString());
        }
        String method = request.getMethod();
        if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method)) {
            return true;
        }
        String expected = (String) session.getAttribute(SessionUserHolder.CSRF_KEY);
        String actual = request.getHeader("X-CSRF-TOKEN");
        if (actual == null || actual.isEmpty()) {
            actual = request.getParameter("_csrf");
        }
        if (expected == null || !expected.equals(actual)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF 校验失败，请刷新页面重试");
            return false;
        }
        return true;
    }
}
