package com.cloudmall.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * CloudMall 网关启动入口。
 *
 * <p>微服务需要 Gateway 为外部请求提供统一入口，并集中处理路由等跨服务能力，
 * 避免客户端直接维护多个服务地址。Gateway 工作在应用层，理解服务名、路由和过滤器；
 * Nginx 更偏向通用反向代理、静态资源和传输层负载均衡，二者可以按部署需要配合使用。</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
public class CloudGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(CloudGatewayApplication.class, args);
    }
}
