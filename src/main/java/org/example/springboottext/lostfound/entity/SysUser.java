package org.example.springboottext.lostfound.entity;

import lombok.Data;

import java.time.LocalDateTime;

// 系统用户，对应 sys_user 表
@Data
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    // ADMIN 是管理员，USER 是普通用户
    private String role;
    // 1 正常，0 禁用
    private Integer status;
    private LocalDateTime createTime;

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
