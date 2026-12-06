package org.example.springboottext.lostfound.entity;

import lombok.Data;

// 登录和注册共用的请求参数
@Data
public class AuthRequest {
    private String username;
    private String password;
    private String nickname;
    private String confirmPassword;
}
