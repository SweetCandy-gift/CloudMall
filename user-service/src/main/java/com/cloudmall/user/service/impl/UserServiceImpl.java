package com.cloudmall.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cloudmall.user.dto.UserRegisterDTO;
import com.cloudmall.user.entity.SysUser;
import com.cloudmall.user.exception.UserBusinessException;
import com.cloudmall.user.mapper.UserMapper;
import com.cloudmall.user.service.UserService;
import com.cloudmall.user.vo.UserVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户业务服务实现。
 *
 * <p>微服务中每个服务应独立管理自己的数据库：用户表结构和写入规则只由用户服务负责，
 * 其他服务通过 API 获取用户信息，避免共享表导致跨服务强耦合和无法独立发布。</p>
 */
@Service
public class UserServiceImpl implements UserService {

    private static final int NORMAL_STATUS = 1;

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserVO register(UserRegisterDTO registerDTO) {
        String username = registerDTO.username().trim();
        Long existingUsers = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (existingUsers > 0) {
            throw new UserBusinessException(HttpStatus.CONFLICT, "用户名已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        SysUser user = new SysUser();
        user.setUsername(username);
        // 原始密码绝不能写入数据库，只保存 BCrypt 单向哈希结果。
        user.setPassword(passwordEncoder.encode(registerDTO.password()));
        user.setNickname(registerDTO.nickname());
        user.setPhone(registerDTO.phone());
        user.setStatus(NORMAL_STATUS);
        user.setCreateTime(now);
        user.setUpdateTime(now);

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException exception) {
            // 数据库唯一索引处理并发注册竞态，业务层查询用于尽早给出友好提示。
            throw new UserBusinessException(HttpStatus.CONFLICT, "用户名已存在");
        }
        return toUserVO(user);
    }

    @Override
    public UserVO getById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new UserBusinessException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        return toUserVO(user);
    }

    private UserVO toUserVO(SysUser user) {
        return new UserVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getPhone(),
                user.getStatus());
    }
}
