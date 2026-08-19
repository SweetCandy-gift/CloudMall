package com.cloudmall.order.messaging;

/**
 * 订单创建消息，只携带消费者识别事件所需的最小字段。
 */
public record OrderCreatedMessage(Long orderId, Long userId, String messageType) {
}
