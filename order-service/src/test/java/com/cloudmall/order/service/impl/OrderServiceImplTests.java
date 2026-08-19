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
import com.cloudmall.order.vo.OrderVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTests {

    @Mock
    private OrderMapper orderMapper;
    @Mock
    private UserClient userClient;
    @Mock
    private ProductClient productClient;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderMapper, userClient, productClient, eventPublisher);
    }

    @Test
    void shouldCreateOrderFromRemoteUserAndProduct() {
        when(userClient.getUser(3L)).thenReturn(new UserDTO(3L, "alice", "Alice"));
        when(productClient.getProduct(7L)).thenReturn(new ProductDTO(
                7L, "机械键盘", new BigDecimal("199.00"), 20, 1));
        when(orderMapper.insert(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(10L);
            return 1;
        });

        OrderVO result = orderService.create(new OrderCreateDTO(3L, 7L, 2));

        assertEquals(10L, result.id());
        assertEquals("机械键盘", result.productName());
        assertEquals(new BigDecimal("398.00"), result.totalAmount());
        assertEquals(0, result.status());
        assertNotNull(result.orderNo());
        verify(userClient).getUser(3L);
        verify(productClient).getProduct(7L);
        verify(orderMapper).insert(org.mockito.ArgumentMatchers.<Order>argThat(order ->
                order.getPrice().compareTo(new BigDecimal("199.00")) == 0
                        && order.getQuantity() == 2));
        verify(eventPublisher).publishEvent(org.mockito.ArgumentMatchers.<OrderCreatedEvent>argThat(event ->
                event.orderId().equals(10L) && event.userId().equals(3L)));
    }

    @Test
    void shouldReturnOrderById() {
        when(orderMapper.selectById(10L)).thenReturn(order(10L));

        OrderVO result = orderService.getById(10L);

        assertEquals(10L, result.id());
        assertEquals("ORD202608200001", result.orderNo());
        assertEquals("机械键盘", result.productName());
    }

    @Test
    void shouldReportMissingOrder() {
        when(orderMapper.selectById(99L)).thenReturn(null);

        OrderBusinessException exception = assertThrows(
                OrderBusinessException.class, () -> orderService.getById(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("订单不存在", exception.getMessage());
    }

    @Test
    void shouldRejectEmptyProductResponse() {
        when(userClient.getUser(3L)).thenReturn(new UserDTO(3L, "alice", "Alice"));
        when(productClient.getProduct(7L)).thenReturn(null);

        OrderBusinessException exception = assertThrows(OrderBusinessException.class,
                () -> orderService.create(new OrderCreateDTO(3L, 7L, 2)));

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
    }

    private Order order(Long id) {
        LocalDateTime now = LocalDateTime.of(2026, 8, 20, 12, 0);
        Order order = new Order();
        order.setId(id);
        order.setOrderNo("ORD202608200001");
        order.setUserId(3L);
        order.setProductId(7L);
        order.setProductName("机械键盘");
        order.setPrice(new BigDecimal("199.00"));
        order.setQuantity(2);
        order.setTotalAmount(new BigDecimal("398.00"));
        order.setStatus(0);
        order.setCreateTime(now);
        order.setUpdateTime(now);
        return order;
    }
}
