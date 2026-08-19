package com.cloudmall.order;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "spring.cloud.service-registry.auto-registration.enabled=false")
class OrderServiceApplicationTests {

    @Autowired
    private NacosDiscoveryProperties discoveryProperties;

    @Test
    void contextLoads() {
        assertEquals("order-service", discoveryProperties.getService());
        assertEquals("127.0.0.1:8848", discoveryProperties.getServerAddr());
        assertEquals("DEFAULT_GROUP", discoveryProperties.getGroup());
    }
}
