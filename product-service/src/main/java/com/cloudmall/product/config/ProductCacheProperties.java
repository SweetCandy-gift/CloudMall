package com.cloudmall.product.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 商品缓存配置，TTL 可按环境调整，无需修改业务代码。
 */
@ConfigurationProperties(prefix = "product.cache")
public class ProductCacheProperties {

    private Duration detailTtl = Duration.ofMinutes(10);

    public Duration getDetailTtl() {
        return detailTtl;
    }

    public void setDetailTtl(Duration detailTtl) {
        this.detailTtl = detailTtl;
    }
}
