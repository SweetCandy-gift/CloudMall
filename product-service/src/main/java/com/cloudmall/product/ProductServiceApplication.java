package com.cloudmall.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import com.cloudmall.product.config.ProductCacheProperties;

/**
 * 商品服务启动入口。
 *
 * <p>微服务实例的地址会随部署和扩容动态变化，服务注册发现让实例主动上报地址，
 * 其他组件无需维护固定 IP 即可找到可用服务。</p>
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableConfigurationProperties(ProductCacheProperties.class)
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
