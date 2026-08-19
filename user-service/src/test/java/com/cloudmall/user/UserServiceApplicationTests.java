package com.cloudmall.user;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.cloudmall.user.config.JwtProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.cloud.service-registry.auto-registration.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:cloudmall-user;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class UserServiceApplicationTests {

    @Autowired
    private NacosDiscoveryProperties discoveryProperties;

    @Autowired
    private JwtProperties jwtProperties;

    @Test
    void contextLoads() {
        assertEquals("user-service", discoveryProperties.getService());
        assertEquals("127.0.0.1:8848", discoveryProperties.getServerAddr());
        assertEquals("DEFAULT_GROUP", discoveryProperties.getGroup());
        assertEquals("cloud-mall", jwtProperties.getIssuer());
        assertEquals(java.time.Duration.ofHours(2), jwtProperties.getExpiration());
    }
}
