package com.cloudmall.user.web;

import com.cloudmall.common.dto.UserDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户查询接口。
 *
 * <p>v0.4 尚未接入数据库，因此返回可预测的演示数据，仅用于验证服务间通信链路。</p>
 */
@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping("/{id}")
    public UserDTO getUser(@PathVariable("id") Long id) {
        return new UserDTO(id, "user-" + id, "演示用户" + id);
    }
}
