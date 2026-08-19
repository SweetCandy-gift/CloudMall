package com.cloudmall.product;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.cloudmall.product.config.ProductCacheProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.cloud.service-registry.auto-registration.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:cloudmall-product;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class ProductServiceApplicationTests {

    @Autowired
    private NacosDiscoveryProperties discoveryProperties;

    @Autowired
    private ProductCacheProperties cacheProperties;

    @Test
    void contextLoads() {
        assertEquals("product-service", discoveryProperties.getService());
        assertEquals("127.0.0.1:8848", discoveryProperties.getServerAddr());
        assertEquals("DEFAULT_GROUP", discoveryProperties.getGroup());
        assertEquals(Duration.ofMinutes(10), cacheProperties.getDetailTtl());
    }
}
