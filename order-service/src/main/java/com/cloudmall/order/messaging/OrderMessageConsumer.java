package com.cloudmall.order.messaging;

import com.cloudmall.order.config.RabbitMqConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 订单创建消息消费者。
 *
 * <p>消费者与订单 HTTP 请求异步执行，因此消费速度或短暂故障不会延长正常的订单创建流程。</p>
 */
@Component
public class OrderMessageConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(OrderMessageConsumer.class);

    @RabbitListener(queues = RabbitMqConfig.ORDER_QUEUE)
    public void consume(OrderCreatedMessage message) {
        // v0.9 只验证异步通信链路，不在消费者中扣减库存、支付或开启分布式事务。
        LOGGER.info("订单创建消息消费成功，orderId={}，userId={}，messageType={}",
                message.orderId(), message.userId(), message.messageType());
    }
}
