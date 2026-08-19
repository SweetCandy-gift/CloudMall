package com.cloudmall.order.messaging;

/**
 * 数据库事务内发布的订单创建事件，由 MQ 生产者在事务提交后处理。
 */
public record OrderCreatedEvent(Long orderId, Long userId) {
}
