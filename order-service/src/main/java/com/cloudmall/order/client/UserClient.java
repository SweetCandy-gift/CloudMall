package com.cloudmall.order.client;

import com.cloudmall.common.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 用户服务远程客户端。
 *
 * <p>这里不配置固定 URL，Feign 会把 {@code user-service} 作为服务名，
 * 通过 Nacos 服务发现和 Spring Cloud LoadBalancer 选择可用实例。</p>
 */
@FeignClient(name = "user-service", path = "/users")
public interface UserClient {

    @GetMapping("/{id}")
    UserDTO getUser(@PathVariable("id") Long id);
}
