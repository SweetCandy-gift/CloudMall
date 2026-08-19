package com.cloudmall.user.service;

import com.cloudmall.user.dto.UserRegisterDTO;
import com.cloudmall.user.vo.UserVO;

/**
 * 用户业务服务，集中维护注册和查询规则。
 */
public interface UserService {

    UserVO register(UserRegisterDTO registerDTO);

    UserVO getById(Long id);
}
