package com.cloudmall.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.cloudmall.common.security.JwtTokenCodec;
import com.cloudmall.user.dto.UserLoginDTO;
import com.cloudmall.user.dto.UserRegisterDTO;
import com.cloudmall.user.entity.SysUser;
import com.cloudmall.user.exception.UserBusinessException;
import com.cloudmall.user.mapper.UserMapper;
import com.cloudmall.user.vo.UserVO;
import com.cloudmall.user.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTests {

    @Mock
    private UserMapper userMapper;
    @Mock
    private JwtTokenCodec jwtTokenCodec;

    private PasswordEncoder passwordEncoder;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder(4);
        userService = new UserServiceImpl(userMapper, passwordEncoder, jwtTokenCodec);
    }

    @Test
    void shouldRegisterUserWithBCryptPassword() {
        when(userMapper.selectCount(org.mockito.ArgumentMatchers.<Wrapper<SysUser>>any())).thenReturn(0L);
        when(userMapper.insert(any(SysUser.class))).thenAnswer(invocation -> {
            SysUser user = invocation.getArgument(0);
            user.setId(10L);
            return 1;
        });

        UserVO result = userService.register(
                new UserRegisterDTO(" alice ", "password123", "Alice", "13800138000"));

        assertEquals(10L, result.id());
        assertEquals("alice", result.username());
        verify(userMapper).insert(org.mockito.ArgumentMatchers.<SysUser>argThat(user -> {
            assertFalse("password123".equals(user.getPassword()));
            assertTrue(passwordEncoder.matches("password123", user.getPassword()));
            return true;
        }));
    }

    @Test
    void shouldRejectDuplicateUsername() {
        when(userMapper.selectCount(org.mockito.ArgumentMatchers.<Wrapper<SysUser>>any())).thenReturn(1L);

        UserBusinessException exception = assertThrows(UserBusinessException.class,
                () -> userService.register(
                        new UserRegisterDTO("alice", "password123", "Alice", null)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals("用户名已存在", exception.getMessage());
        verify(userMapper, never()).insert(org.mockito.ArgumentMatchers.<SysUser>any());
    }

    @Test
    void shouldLoginWithBCryptPasswordAndReturnToken() {
        SysUser user = new SysUser();
        user.setId(7L);
        user.setUsername("alice");
        user.setPassword(passwordEncoder.encode("password123"));
        when(userMapper.selectOne(org.mockito.ArgumentMatchers.<Wrapper<SysUser>>any()))
                .thenReturn(user);
        when(jwtTokenCodec.generate(7L)).thenReturn("signed-jwt");

        LoginVO result = userService.login(new UserLoginDTO(" alice ", "password123"));

        assertEquals("signed-jwt", result.token());
        verify(jwtTokenCodec).generate(7L);
    }

    @Test
    void shouldRejectWrongLoginPassword() {
        SysUser user = new SysUser();
        user.setId(7L);
        user.setUsername("alice");
        user.setPassword(passwordEncoder.encode("password123"));
        when(userMapper.selectOne(org.mockito.ArgumentMatchers.<Wrapper<SysUser>>any()))
                .thenReturn(user);

        UserBusinessException exception = assertThrows(UserBusinessException.class,
                () -> userService.login(new UserLoginDTO("alice", "wrong-password")));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        assertEquals("用户名或密码错误", exception.getMessage());
        verify(jwtTokenCodec, never()).generate(org.mockito.ArgumentMatchers.anyLong());
    }

    @Test
    void shouldReturnUserByIdWithoutPassword() {
        SysUser user = new SysUser();
        user.setId(7L);
        user.setUsername("user-7");
        user.setPassword("stored-hash");
        user.setNickname("演示用户7");
        user.setStatus(1);
        when(userMapper.selectById(7L)).thenReturn(user);

        UserVO result = userService.getById(7L);

        assertEquals(7L, result.id());
        assertEquals("演示用户7", result.nickname());
    }

    @Test
    void shouldReportMissingUser() {
        when(userMapper.selectById(99L)).thenReturn(null);

        UserBusinessException exception = assertThrows(
                UserBusinessException.class, () -> userService.getById(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }
}
