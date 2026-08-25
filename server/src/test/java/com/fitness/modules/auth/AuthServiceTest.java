package com.fitness.modules.auth;

import com.fitness.common.BusinessException;
import com.fitness.modules.auth.dto.LoginRequest;
import com.fitness.modules.auth.dto.RegisterRequest;
import com.fitness.modules.auth.vo.LoginResponse;
import com.fitness.modules.user.entity.User;
import com.fitness.modules.user.mapper.UserMapper;
import com.fitness.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private JwtUtil jwtUtil;

    @Test
    void register_creates_user_and_returns_token() {
        AuthService service = service();
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(jwtUtil.generateToken(any())).thenReturn("jwt-token");

        RegisterRequest request = new RegisterRequest();
        request.setUsername("alice");
        request.setPassword("secret123");
        request.setNickname("小艾");

        LoginResponse response = service.register(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("小艾", response.getUser().getNickname());
        verify(userMapper).insert(any(User.class));
    }

    @Test
    void register_rejects_duplicate_username() {
        AuthService service = service();
        when(userMapper.selectCount(any())).thenReturn(1L);

        RegisterRequest request = new RegisterRequest();
        request.setUsername("alice");
        request.setPassword("secret123");

        BusinessException exception = assertThrows(BusinessException.class,
                () -> service.register(request));

        assertEquals(409, exception.getCode());
    }

    @Test
    void login_returns_token_with_correct_password() {
        AuthService service = service();
        User user = user(7L, "alice", new BCryptPasswordEncoder().encode("secret123"));
        when(userMapper.selectOne(any())).thenReturn(user);
        when(jwtUtil.generateToken(7L)).thenReturn("jwt-token");

        LoginResponse response = service.login(loginRequest("alice", "secret123"));

        assertEquals("jwt-token", response.getToken());
        assertEquals(7L, response.getUser().getId());
    }

    @Test
    void login_rejects_wrong_password() {
        AuthService service = service();
        User user = user(7L, "alice", new BCryptPasswordEncoder().encode("secret123"));
        when(userMapper.selectOne(any())).thenReturn(user);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> service.login(loginRequest("alice", "wrong-password")));

        assertEquals(401, exception.getCode());
    }

    @Test
    void login_rejects_unknown_user() {
        AuthService service = service();
        when(userMapper.selectOne(any())).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> service.login(loginRequest("nobody", "secret123")));

        assertEquals(401, exception.getCode());
    }

    @Test
    void password_is_encoded_with_bcrypt() {
        AuthService service = service();
        when(userMapper.selectCount(any())).thenReturn(0L);
        when(jwtUtil.generateToken(any())).thenReturn("jwt-token");

        RegisterRequest request = new RegisterRequest();
        request.setUsername("bob");
        request.setPassword("secret123");

        service.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).insert(captor.capture());
        String hash = captor.getValue().getPasswordHash();
        assertTrue(hash.startsWith("$2"), "密码应以 BCrypt 哈希存储");
        assertTrue(new BCryptPasswordEncoder().matches("secret123", hash));
    }

    private AuthService service() {
        return new AuthService(userMapper, jwtUtil, new BCryptPasswordEncoder());
    }

    private LoginRequest loginRequest(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }

    private User user(Long id, String username, String passwordHash) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPasswordHash(passwordHash);
        user.setNickname("自用账号");
        return user;
    }
}
