package com.cloudmall.order;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.cloudmall.order.client.UserClient;
import com.cloudmall.order.client.ProductClient;
import com.cloudmall.order.config.RabbitMqConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Qualifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "spring.cloud.service-registry.auto-registration.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:cloudmall-order;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
class OrderServiceApplicationTests {

    @Autowired
    private NacosDiscoveryProperties discoveryProperties;

    @Autowired
    private UserClient userClient;

    @Autowired
    private ProductClient productClient;

    @Autowired
    @Qualifier("orderQueue")
    private Queue orderQueue;

    @Autowired
    private DirectExchange orderExchange;

    @Autowired
    private Binding orderBinding;

    @Autowired
    private MessageConverter rabbitMessageConverter;

    @Test
    void contextLoads() {
        assertEquals("order-service", discoveryProperties.getService());
        assertEquals("127.0.0.1:8848", discoveryProperties.getServerAddr());
        assertEquals("DEFAULT_GROUP", discoveryProperties.getGroup());
        assertNotNull(userClient);
        assertNotNull(productClient);
        assertEquals(RabbitMqConfig.ORDER_QUEUE, orderQueue.getName());
        assertEquals(RabbitMqConfig.ORDER_EXCHANGE, orderExchange.getName());
        assertEquals(RabbitMqConfig.ORDER_QUEUE, orderBinding.getDestination());
        assertEquals(RabbitMqConfig.ORDER_EXCHANGE, orderBinding.getExchange());
        assertEquals(RabbitMqConfig.ORDER_CREATED_ROUTING_KEY, orderBinding.getRoutingKey());
        assertEquals(Jackson2JsonMessageConverter.class, rabbitMessageConverter.getClass());
    }
}
