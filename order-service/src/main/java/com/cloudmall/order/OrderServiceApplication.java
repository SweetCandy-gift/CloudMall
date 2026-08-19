package com.cloudmall.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

import com.cloudmall.order.client.UserClient;
import com.cloudmall.order.client.ProductClient;

/**
 * 订单服务启动入口。
 *
 * <p>微服务实例的地址会随部署和扩容动态变化，服务注册发现让实例主动上报地址，
 * 其他组件无需维护固定 IP 即可找到可用服务。</p>
 *
 * <p>Feign 使用声明式接口描述远程 HTTP 契约，减少手写请求与解析代码；
 * 配合 Nacos 和 LoadBalancer 后，调用方只依赖服务名，不依赖具体实例地址。</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(clients = {UserClient.class, ProductClient.class})
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
