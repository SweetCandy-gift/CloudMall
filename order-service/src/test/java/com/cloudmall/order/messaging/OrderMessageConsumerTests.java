package com.cloudmall.order.messaging;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class OrderMessageConsumerTests {

    @Test
    void shouldConsumeOrderCreatedMessage() {
        OrderMessageConsumer consumer = new OrderMessageConsumer();
        OrderCreatedMessage message = new OrderCreatedMessage(10L, 3L, "ORDER_CREATED");

        assertDoesNotThrow(() -> consumer.consume(message));
    }
}
