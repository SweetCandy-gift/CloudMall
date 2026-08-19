package com.cloudmall.order.web;

import com.cloudmall.common.dto.UserDTO;
import com.cloudmall.order.client.UserClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Feign 服务间通信演示入口。
 *
 * <p>该控制器只验证订单服务调用用户服务的链路，不包含任何订单业务。</p>
 */
@RestController
@RequestMapping("/remote/users")
public class RemoteUserController {

    private final UserClient userClient;

    public RemoteUserController(UserClient userClient) {
        this.userClient = userClient;
    }

    @GetMapping("/{id}")
    public UserDTO getUser(@PathVariable("id") Long id) {
        return userClient.getUser(id);
    }
}
