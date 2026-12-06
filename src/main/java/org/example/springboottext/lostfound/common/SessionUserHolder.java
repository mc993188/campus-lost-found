package org.example.springboottext.lostfound.common;

import org.example.springboottext.lostfound.entity.SysUser;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpSession;

// 从 session 里取当前登录的用户
public final class SessionUserHolder {
    public static final String SESSION_KEY = "loginUser";
    public static final String CSRF_KEY = "csrfToken";

    private SessionUserHolder() {
    }

    public static SysUser current() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        return (SysUser) attributes.getRequest().getSession(true).getAttribute(SESSION_KEY);
    }

    public static SysUser require() {
        SysUser user = current();
        if (user == null) {
            throw new BizException(401, "请先登录");
        }
        return user;
    }

    public static boolean isAdmin() {
        SysUser user = current();
        return user != null && user.isAdmin();
    }

    public static boolean canOperate(Long ownerId) {
        SysUser user = current();
        if (user == null) {
            return false;
        }
        return user.isAdmin() || (ownerId != null && ownerId.equals(user.getId()));
    }

    public static HttpSession session() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest().getSession();
    }
}
