package com.cloudmall.user.service;

import com.cloudmall.user.dto.UserLoginDTO;
import com.cloudmall.user.dto.UserRegisterDTO;
import com.cloudmall.user.vo.LoginVO;
import com.cloudmall.user.vo.UserVO;

/**
 * 用户业务服务，集中维护注册和查询规则。
 */
public interface UserService {

    UserVO register(UserRegisterDTO registerDTO);

    LoginVO login(UserLoginDTO loginDTO);

    UserVO getById(Long id);
}
