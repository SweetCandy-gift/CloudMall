package com.cloudmall.gateway;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;

import java.net.URI;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = "spring.cloud.service-registry.auto-registration.enabled=false")
class CloudGatewayApplicationTests {

    @Autowired
    private RouteDefinitionLocator routeDefinitionLocator;

    @Autowired
    private NacosDiscoveryProperties discoveryProperties;

    @Test
    void shouldLoadNacosDiscoveryAndServiceRoutes() {
        Map<String, RouteDefinition> routes = routeDefinitionLocator.getRouteDefinitions()
                .collectMap(RouteDefinition::getId)
                .block();

        assertNotNull(routes);
        assertRoute(routes.get("user-service-route"), "lb://user-service", "/api/user/**");
        assertRoute(routes.get("product-service-route"), "lb://product-service", "/api/product/**");
        assertRoute(routes.get("order-service-route"), "lb://order-service", "/api/order/**");

        assertEquals("cloud-gateway", discoveryProperties.getService());
        assertEquals("127.0.0.1:8848", discoveryProperties.getServerAddr());
        assertEquals("DEFAULT_GROUP", discoveryProperties.getGroup());
    }

    private void assertRoute(RouteDefinition route, String uri, String pathPattern) {
        assertNotNull(route);
        assertEquals(URI.create(uri), route.getUri());
        assertEquals("Path", route.getPredicates().get(0).getName());
        assertEquals(pathPattern, route.getPredicates().get(0).getArgs().get("_genkey_0"));
        assertEquals("StripPrefix", route.getFilters().get(0).getName());
        assertEquals("2", route.getFilters().get(0).getArgs().get("_genkey_0"));
    }
}
