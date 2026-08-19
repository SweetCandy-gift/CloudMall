package com.cloudmall.order.service.impl;

import com.cloudmall.common.dto.UserDTO;
import com.cloudmall.order.client.ProductClient;
import com.cloudmall.order.client.UserClient;
import com.cloudmall.order.client.dto.ProductDTO;
import com.cloudmall.order.dto.OrderCreateDTO;
import com.cloudmall.order.entity.Order;
import com.cloudmall.order.exception.OrderBusinessException;
import com.cloudmall.order.mapper.OrderMapper;
import com.cloudmall.order.messaging.OrderCreatedEvent;
import com.cloudmall.order.service.OrderService;
import com.cloudmall.order.vo.OrderVO;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 订单业务服务实现。
 *
 * <p>订单服务需要调用其他微服务，因为用户资料和商品资料分别由对应服务拥有；
 * 订单服务不能跨库读取它们的表，只能通过稳定 API 校验用户并取得商品快照。</p>
 *
 * <p>当前不实现库存扣减。跨服务扣减需要处理并发、幂等、超卖、失败补偿和分布式一致性，
 * 本阶段只完成订单最小闭环，避免用不完整方案造成错误库存。</p>
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final int CREATED_STATUS = 0;
    private static final DateTimeFormatter ORDER_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final OrderMapper orderMapper;
    private final UserClient userClient;
    private final ProductClient productClient;
    private final ApplicationEventPublisher eventPublisher;

    public OrderServiceImpl(
            OrderMapper orderMapper,
            UserClient userClient,
            ProductClient productClient,
            ApplicationEventPublisher eventPublisher) {
        this.orderMapper = orderMapper;
        this.userClient = userClient;
        this.productClient = productClient;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OrderVO create(OrderCreateDTO createDTO) {
        UserDTO user = userClient.getUser(createDTO.userId());
        if (user == null) {
            throw new OrderBusinessException(HttpStatus.BAD_GATEWAY, "用户服务未返回用户信息");
        }
        ProductDTO product = productClient.getProduct(createDTO.productId());
        if (product == null) {
            throw new OrderBusinessException(HttpStatus.BAD_GATEWAY, "商品服务未返回商品信息");
        }

        LocalDateTime now = LocalDateTime.now();
        BigDecimal totalAmount = product.price()
                .multiply(BigDecimal.valueOf(createDTO.quantity()))
                .setScale(2, RoundingMode.HALF_UP);

        Order order = new Order();
        order.setOrderNo(generateOrderNo(now));
        order.setUserId(user.id());
        order.setProductId(product.id());
        order.setProductName(product.name());
        order.setPrice(product.price());
        order.setQuantity(createDTO.quantity());
        order.setTotalAmount(totalAmount);
        order.setStatus(CREATED_STATUS);
        order.setCreateTime(now);
        order.setUpdateTime(now);
        // 这里只保存订单和商品快照，不调用商品写接口，也不修改库存。
        orderMapper.insert(order);
        // 先发布本地事件，MQ 生产者会在数据库事务提交后发送，避免订单回滚时误发消息。
        eventPublisher.publishEvent(new OrderCreatedEvent(order.getId(), order.getUserId()));
        return toOrderVO(order);
    }

    @Override
    public OrderVO getById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new OrderBusinessException(HttpStatus.NOT_FOUND, "订单不存在");
        }
        return toOrderVO(order);
    }

    private String generateOrderNo(LocalDateTime now) {
        String randomSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "ORD" + now.format(ORDER_TIME_FORMATTER) + randomSuffix;
    }

    private OrderVO toOrderVO(Order order) {
        return new OrderVO(
                order.getId(),
                order.getOrderNo(),
                order.getUserId(),
                order.getProductId(),
                order.getProductName(),
                order.getPrice(),
                order.getQuantity(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreateTime(),
                order.getUpdateTime());
    }
}
