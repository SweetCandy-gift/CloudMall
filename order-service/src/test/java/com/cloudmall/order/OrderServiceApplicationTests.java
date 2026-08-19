package com.cloudmall.order;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.cloudmall.order.client.UserClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = "spring.cloud.service-registry.auto-registration.enabled=false")
class OrderServiceApplicationTests {

    @Autowired
    private NacosDiscoveryProperties discoveryProperties;

    @Autowired
    private UserClient userClient;

    @Test
    void contextLoads() {
        assertEquals("order-service", discoveryProperties.getService());
        assertEquals("127.0.0.1:8848", discoveryProperties.getServerAddr());
        assertEquals("DEFAULT_GROUP", discoveryProperties.getGroup());
        assertNotNull(userClient);
    }
}
