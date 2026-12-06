package org.example.springboottext.lostfound.service;

import org.example.springboottext.lostfound.common.BizException;
import org.example.springboottext.lostfound.entity.AuthRequest;
import org.example.springboottext.lostfound.entity.SysUser;
import org.example.springboottext.lostfound.entity.UserInfo;
import org.example.springboottext.lostfound.mapper.SysUserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

// 登录和注册的逻辑
@Service
public class AuthService {
    private final SysUserMapper userMapper;
    private final BCryptPasswordEncoder encoder;

    public AuthService(SysUserMapper userMapper, BCryptPasswordEncoder encoder) {
        this.userMapper = userMapper;
        this.encoder = encoder;
    }

    public UserInfo login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new BizException("账号和密码不能为空");
        }
        SysUser user = userMapper.findByUsername(username.trim());
        if (user == null || !encoder.matches(password, user.getPassword())) {
            throw new BizException(401, "账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(403, "账号已被禁用，请联系管理员");
        }
        return UserInfo.from(user);
    }

    public UserInfo register(AuthRequest request) {
        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        String password = request.getPassword() == null ? "" : request.getPassword();
        String nickname = request.getNickname() == null ? "" : request.getNickname().trim();
        if (!username.matches("[A-Za-z0-9_]{4,20}")) {
            throw new BizException("账号须为 4—20 位字母、数字或下划线");
        }
        if (password.length() < 6 || password.length() > 32) {
            throw new BizException("密码长度须为 6—32 位");
        }
        if (!password.equals(request.getConfirmPassword())) {
            throw new BizException("两次输入的密码不一致");
        }
        if (nickname.isEmpty() || nickname.length() > 20) {
            throw new BizException("昵称不能为空且不超过 20 字");
        }
        if (userMapper.findByUsername(username) != null) {
            throw new BizException("该账号已被注册");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setNickname(nickname);
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
        return UserInfo.from(user);
    }
}
