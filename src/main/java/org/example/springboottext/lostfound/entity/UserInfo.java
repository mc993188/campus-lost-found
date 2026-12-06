package org.example.springboottext.lostfound.entity;

import lombok.Data;

// 返回给前端的用户信息，不带密码
@Data
public class UserInfo {
    private Long id;
    private String username;
    private String nickname;
    private String role;

    public static UserInfo from(SysUser user) {
        UserInfo info = new UserInfo();
        info.setId(user.getId());
        info.setUsername(user.getUsername());
        info.setNickname(user.getNickname());
        info.setRole(user.getRole());
        return info;
    }
}
