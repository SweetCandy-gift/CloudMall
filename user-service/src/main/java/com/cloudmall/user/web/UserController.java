package com.cloudmall.user.web;

import com.cloudmall.user.dto.UserLoginDTO;
import com.cloudmall.user.dto.UserRegisterDTO;
import com.cloudmall.user.service.UserService;
import com.cloudmall.user.vo.LoginVO;
import com.cloudmall.user.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户注册与查询接口，只负责 HTTP 参数和响应，业务规则由 UserService 维护。
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserVO register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        return userService.register(registerDTO);
    }

    @PostMapping("/login")
    public LoginVO login(@Valid @RequestBody UserLoginDTO loginDTO) {
        return userService.login(loginDTO);
    }

    @GetMapping("/{id}")
    public UserVO getUser(@PathVariable("id") Long id) {
        return userService.getById(id);
    }
}
