package com.cloudmall.order.messaging;

import com.cloudmall.order.config.RabbitMqConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 订单消息生产者。
 *
 * <p>同步调用会让调用方等待下游处理结果，适合创建订单前必须立即确认的用户和商品查询；
 * 异步消息先写入队列，消费者随后独立处理，适合不应阻塞订单响应的后续事件。</p>
 */
@Component
public class OrderMessagePublisher {

    public static final String ORDER_CREATED_MESSAGE_TYPE = "ORDER_CREATED";

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderMessagePublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public OrderMessagePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishOrderCreated(OrderCreatedEvent event) {
        OrderCreatedMessage message = new OrderCreatedMessage(
                event.orderId(), event.userId(), ORDER_CREATED_MESSAGE_TYPE);
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.ORDER_EXCHANGE,
                    RabbitMqConfig.ORDER_CREATED_ROUTING_KEY,
                    message);
            LOGGER.info("订单创建消息发送成功，orderId={}，userId={}", message.orderId(), message.userId());
        } catch (AmqpException exception) {
            // 数据库事务已经提交；v0.9 暂不实现分布式事务，仅记录发送失败供后续补偿方案处理。
            LOGGER.error("订单创建消息发送失败，orderId={}，error={}", event.orderId(), exception.getMessage());
        }
    }
}
