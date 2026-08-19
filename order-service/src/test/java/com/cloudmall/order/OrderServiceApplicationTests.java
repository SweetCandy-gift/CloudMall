package com.cloudmall.order;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.cloudmall.order.client.UserClient;
import com.cloudmall.order.client.ProductClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "spring.cloud.service-registry.auto-registration.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:cloudmall-order;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class OrderServiceApplicationTests {

    @Autowired
    private NacosDiscoveryProperties discoveryProperties;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProductClient productClient;

    @Test
    void contextLoads() {
        assertEquals("order-service", discoveryProperties.getService());
        assertEquals("127.0.0.1:8848", discoveryProperties.getServerAddr());
        assertEquals("DEFAULT_GROUP", discoveryProperties.getGroup());
        assertNotNull(userClient);
        assertNotNull(productClient);
    }
}
