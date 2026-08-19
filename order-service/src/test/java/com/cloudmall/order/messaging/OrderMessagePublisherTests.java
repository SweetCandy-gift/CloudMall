package com.cloudmall.order.messaging;

import com.cloudmall.order.config.RabbitMqConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OrderMessagePublisherTests {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    void shouldSendOrderCreatedMessageToConfiguredRoute() {
        OrderMessagePublisher publisher = new OrderMessagePublisher(rabbitTemplate);

        publisher.publishOrderCreated(new OrderCreatedEvent(10L, 3L));

        ArgumentCaptor<OrderCreatedMessage> messageCaptor =
                ArgumentCaptor.forClass(OrderCreatedMessage.class);
        verify(rabbitTemplate).convertAndSend(
                org.mockito.ArgumentMatchers.eq(RabbitMqConfig.ORDER_EXCHANGE),
                org.mockito.ArgumentMatchers.eq(RabbitMqConfig.ORDER_CREATED_ROUTING_KEY),
                messageCaptor.capture());
        OrderCreatedMessage message = messageCaptor.getValue();
        assertEquals(10L, message.orderId());
        assertEquals(3L, message.userId());
        assertEquals(OrderMessagePublisher.ORDER_CREATED_MESSAGE_TYPE, message.messageType());
    }
}
