package com.fitness.modules.auth;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fitness.common.BusinessException;
import com.fitness.modules.auth.dto.LoginRequest;
import com.fitness.modules.auth.dto.RegisterRequest;
import com.fitness.modules.auth.vo.LoginResponse;
import com.fitness.modules.user.entity.User;
import com.fitness.modules.user.mapper.UserMapper;
import com.fitness.modules.user.vo.UserVO;
import com.fitness.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        if (!StringUtils.hasText(username)) {
            throw new BusinessException(400, "用户名不能为空");
        }
        Long exists = userMapper.selectCount(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
        if (exists != null && exists > 0) {
            log.warn("注册失败：用户名已存在，username={}", username);
            throw new BusinessException(409, "用户名已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname())
                ? request.getNickname().trim()
                : username);
        userMapper.insert(user);

        String token = jwtUtil.generateToken(user.getId());
        return new LoginResponse(token, UserVO.from(user));
    }

    public LoginResponse login(LoginRequest request) {
        String username = request.getUsername().trim();
        User user = userMapper.selectOne(
                Wrappers.<User>lambdaQuery().eq(User::getUsername, username));
        if (user == null || Integer.valueOf(1).equals(user.getDeleted())) {
            log.warn("登录失败：用户不存在，username={}", username);
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("登录失败：密码错误，userId={}", user.getId());
            throw new BusinessException(401, "用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId());
        return new LoginResponse(token, UserVO.from(user));
    }
}
